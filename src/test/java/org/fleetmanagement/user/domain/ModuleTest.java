package org.fleetmanagement.user.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.fleetmanagement.user.domain.ModuleTestSamples.*;
import static org.fleetmanagement.user.domain.PermissionTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.fleetmanagement.user.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ModuleTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Module.class);
        Module module1 = getModuleSample1();
        Module module2 = new Module();
        assertThat(module1).isNotEqualTo(module2);

        module2.setId(module1.getId());
        assertThat(module1).isEqualTo(module2);

        module2 = getModuleSample2();
        assertThat(module1).isNotEqualTo(module2);
    }

    @Test
    void permissionsTest() {
        Module module = getModuleRandomSampleGenerator();
        Permission permissionBack = getPermissionRandomSampleGenerator();

        module.addPermissions(permissionBack);
        assertThat(module.getPermissions()).containsOnly(permissionBack);
        assertThat(permissionBack.getModules()).containsOnly(module);

        module.removePermissions(permissionBack);
        assertThat(module.getPermissions()).doesNotContain(permissionBack);
        assertThat(permissionBack.getModules()).doesNotContain(module);

        module.permissions(new HashSet<>(Set.of(permissionBack)));
        assertThat(module.getPermissions()).containsOnly(permissionBack);
        assertThat(permissionBack.getModules()).containsOnly(module);

        module.setPermissions(new HashSet<>());
        assertThat(module.getPermissions()).doesNotContain(permissionBack);
        assertThat(permissionBack.getModules()).doesNotContain(module);
    }
}
