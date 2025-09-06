package org.fleetmanagement.user.service.mapper;

import java.util.Set;
import java.util.stream.Collectors;
import org.fleetmanagement.user.domain.Module;
import org.fleetmanagement.user.domain.Permission;
import org.fleetmanagement.user.service.dto.ModuleDTO;
import org.fleetmanagement.user.service.dto.PermissionDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Module} and its DTO {@link ModuleDTO}.
 */
@Mapper(componentModel = "spring")
public interface ModuleMapper extends EntityMapper<ModuleDTO, Module> {
    @Mapping(target = "permissions", source = "permissions", qualifiedByName = "permissionIdSet")
    ModuleDTO toDto(Module s);

    @Mapping(target = "permissions", ignore = true)
    @Mapping(target = "removePermissions", ignore = true)
    Module toEntity(ModuleDTO moduleDTO);

    @Named("permissionId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PermissionDTO toDtoPermissionId(Permission permission);

    @Named("permissionIdSet")
    default Set<PermissionDTO> toDtoPermissionIdSet(Set<Permission> permission) {
        return permission.stream().map(this::toDtoPermissionId).collect(Collectors.toSet());
    }
}
