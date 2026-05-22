package com.mostafa.airbnbbackend.config;

import com.mostafa.airbnbbackend.user.entity.Authority;
import com.mostafa.airbnbbackend.user.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SecurityUtils {

    public static final String ROLE_TENANT = "ROLE_TENANT";
    public static final String ROLE_LANDLORD = "ROLE_LANDLORD";

    public static final String CLAIMS_NAMESPACE_PREFIX = "https://www.mostafa.com/";
    public static final String CLAIMS_NAMESPACE = CLAIMS_NAMESPACE_PREFIX + "roles";

    private static final String CLAIM_EMAIL = CLAIMS_NAMESPACE_PREFIX + "email";
    private static final String CLAIM_GIVEN_NAME = CLAIMS_NAMESPACE_PREFIX + "given_name";
    private static final String CLAIM_FAMILY_NAME = CLAIMS_NAMESPACE_PREFIX + "family_name";
    private static final String CLAIM_NICKNAME = CLAIMS_NAMESPACE_PREFIX + "nickname";
    private static final String CLAIM_PICTURE = CLAIMS_NAMESPACE_PREFIX + "picture";
    private static final String CLAIM_UPDATED_AT = CLAIMS_NAMESPACE_PREFIX + "updated_at";

    private static String pickClaim(Map<String, Object> claims, String... keys) {
        for (String key : keys) {
            Object value = claims.get(key);
            if (value instanceof String s && !s.isBlank()) return s;
        }
        return null;
    }

    public static User mapJwtToUser(Jwt jwt) {
        Map<String, Object> claims = jwt.getClaims();
        User user = new User();

        // Profile claims may live under the standard OIDC name (ID tokens) OR
        // under our Auth0 Action's namespaced key (what the access token now carries).
        String firstName = pickClaim(claims, "given_name", CLAIM_GIVEN_NAME, "nickname", CLAIM_NICKNAME);
        if (firstName != null) user.setFirstName(firstName);

        String lastName = pickClaim(claims, "family_name", CLAIM_FAMILY_NAME);
        if (lastName != null) user.setLastName(lastName);

        String email = pickClaim(claims, "email", CLAIM_EMAIL);
        user.setEmail(email != null ? email : jwt.getSubject());

        String picture = pickClaim(claims, "picture", CLAIM_PICTURE);
        if (picture != null) user.setImageUrl(picture);

        if (claims.get(CLAIMS_NAMESPACE) != null) {
            @SuppressWarnings("unchecked")
            List<String> authoritiesRaw = (List<String>) claims.get(CLAIMS_NAMESPACE);
            Set<Authority> authorities = authoritiesRaw.stream()
                    .map(authority -> {
                        Authority auth = new Authority();
                        auth.setName(authority);
                        return auth;
                    }).collect(Collectors.toSet());
            user.setAuthorities(authorities);
        }
        return user;
    }

    public static List<SimpleGrantedAuthority> extractAuthorityFromClaims(Map<String, Object> claims) {
        return mapRolesToGrantedAuthorities(getRolesFromClaims(claims));
    }

    @SuppressWarnings("unchecked")
    private static Collection<String> getRolesFromClaims(Map<String, Object> claims) {
        return (List<String>) claims.getOrDefault(CLAIMS_NAMESPACE, List.of());
    }

    private static List<SimpleGrantedAuthority> mapRolesToGrantedAuthorities(Collection<String> roles) {
        return roles.stream().filter(role -> role.startsWith("ROLE_")).map(SimpleGrantedAuthority::new).toList();
    }

    public static boolean hasCurrentUserAnyOfAuthorities(String... authorities) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (authentication != null && getAuthorities(authentication)
                .anyMatch(authority -> Arrays.asList(authorities).contains(authority)));
    }

    private static Stream<String> getAuthorities(Authentication authentication) {
        Collection<? extends GrantedAuthority> authorities = authentication
                instanceof JwtAuthenticationToken jwtAuthenticationToken
                ? extractAuthorityFromClaims(jwtAuthenticationToken.getToken().getClaims())
                : authentication.getAuthorities();
        return authorities.stream().map(GrantedAuthority::getAuthority);
    }
}
