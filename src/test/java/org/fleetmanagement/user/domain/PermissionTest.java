package org.fleetmanagement.user.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.fleetmanagement.user.domain.ModuleTestSamples.*;
import static org.fleetmanagement.user.domain.PermissionTestSamples.*;
import static org.fleetmanagement.user.domain.RoleTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.fleetmanagement.user.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PermissionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Permission.class);
        Permission permission1 = getPermissionSample1();
        Permission permission2 = new Permission();
        assertThat(permission1).isNotEqualTo(permission2);

        permission2.setId(permission1.getId());
        assertThat(permission1).isEqualTo(permission2);

        permission2 = getPermissionSample2();
        assertThat(permission1).isNotEqualTo(permission2);
    }

    @Test
    void modulesTest() {
        Permission permission = getPermissionRandomSampleGenerator();
        Module moduleBack = getModuleRandomSampleGenerator();

        permission.addModules(moduleBack);
        assertThat(permission.getModules()).containsOnly(moduleBack);

        permission.removeModules(moduleBack);
        assertThat(permission.getModules()).doesNotContain(moduleBack);

        permission.modules(new HashSet<>(Set.of(moduleBack)));
        assertThat(permission.getModules()).containsOnly(moduleBack);

        permission.setModules(new HashSet<>());
        assertThat(permission.getModules()).doesNotContain(moduleBack);
    }

    @Test
    void rolesTest() {
        Permission permission = getPermissionRandomSampleGenerator();
        Role roleBack = getRoleRandomSampleGenerator();

        permission.addRoles(roleBack);
        assertThat(permission.getRoles()).containsOnly(roleBack);
        assertThat(roleBack.getPermissions()).containsOnly(permission);

        permission.removeRoles(roleBack);
        assertThat(permission.getRoles()).doesNotContain(roleBack);
        assertThat(roleBack.getPermissions()).doesNotContain(permission);

        permission.roles(new HashSet<>(Set.of(roleBack)));
        assertThat(permission.getRoles()).containsOnly(roleBack);
        assertThat(roleBack.getPermissions()).containsOnly(permission);

        permission.setRoles(new HashSet<>());
        assertThat(permission.getRoles()).doesNotContain(roleBack);
        assertThat(roleBack.getPermissions()).doesNotContain(permission);
    }
}
