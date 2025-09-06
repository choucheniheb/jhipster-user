package org.fleetmanagement.user.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.fleetmanagement.user.domain.RoleTestSamples.*;
import static org.fleetmanagement.user.domain.UserTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.fleetmanagement.user.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(User.class);
        User user1 = getUserSample1();
        User user2 = new User();
        assertThat(user1).isNotEqualTo(user2);

        user2.setId(user1.getId());
        assertThat(user1).isEqualTo(user2);

        user2 = getUserSample2();
        assertThat(user1).isNotEqualTo(user2);
    }

    @Test
    void rolesTest() {
        User user = getUserRandomSampleGenerator();
        Role roleBack = getRoleRandomSampleGenerator();

        user.addRoles(roleBack);
        assertThat(user.getRoles()).containsOnly(roleBack);

        user.removeRoles(roleBack);
        assertThat(user.getRoles()).doesNotContain(roleBack);

        user.roles(new HashSet<>(Set.of(roleBack)));
        assertThat(user.getRoles()).containsOnly(roleBack);

        user.setRoles(new HashSet<>());
        assertThat(user.getRoles()).doesNotContain(roleBack);
    }
}
