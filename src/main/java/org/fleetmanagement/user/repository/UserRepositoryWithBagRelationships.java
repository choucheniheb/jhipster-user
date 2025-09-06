package org.fleetmanagement.user.repository;

import java.util.List;
import java.util.Optional;
import org.fleetmanagement.user.domain.User;
import org.springframework.data.domain.Page;

public interface UserRepositoryWithBagRelationships {
    Optional<User> fetchBagRelationships(Optional<User> user);

    List<User> fetchBagRelationships(List<User> users);

    Page<User> fetchBagRelationships(Page<User> users);
}
