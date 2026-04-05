package com.financedashboard.service.security;

import com.financedashboard.domain.enums.Role;
import org.springframework.stereotype.Component;
import java.util.EnumMap;
import java.util.Map;

/**
 * Resolves the correct AccessPolicy implementation for a given role.
 * New roles can be supported by adding a new policy class and
 * registering it in the map below.
 */
@Component
public class AccessPolicyFactory {

    private final Map<Role, AccessPolicy> policyMap;

    public AccessPolicyFactory() {
        this.policyMap = new EnumMap<>(Role.class);
        this.policyMap.put(Role.VIEWER, new ViewerAccessPolicy());
        this.policyMap.put(Role.ANALYST, new AnalystAccessPolicy());
        this.policyMap.put(Role.ADMIN, new AdminAccessPolicy());
    }

    /**
     * Returns the access policy corresponding to the given role.
     *
     * @param role the user's assigned role
     * @return the matching AccessPolicy
     * @throws IllegalArgumentException if the role has no registered policy
     */
    public AccessPolicy getPolicy(Role role) {
        AccessPolicy policy = policyMap.get(role);
        if (policy == null) {
            throw new IllegalArgumentException("No access policy defined for role: " + role);
        }
        return policy;
    }
}
