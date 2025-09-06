import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { mapIdList } from 'app/shared/util/entity-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getPermissions } from 'app/entities/userService/permission/permission.reducer';
import { getEntities as getUsers } from 'app/entities/userService/user/user.reducer';
import { createEntity, getEntity, reset, updateEntity } from './role.reducer';

export const RoleUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const permissions = useAppSelector(state => state.userservice.permission.entities);
  const users = useAppSelector(state => state.userservice.user.entities);
  const roleEntity = useAppSelector(state => state.userservice.role.entity);
  const loading = useAppSelector(state => state.userservice.role.loading);
  const updating = useAppSelector(state => state.userservice.role.updating);
  const updateSuccess = useAppSelector(state => state.userservice.role.updateSuccess);

  const handleClose = () => {
    navigate(`/userservice/role${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getPermissions({}));
    dispatch(getUsers({}));
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }
    if (values.level !== undefined && typeof values.level !== 'number') {
      values.level = Number(values.level);
    }

    const entity = {
      ...roleEntity,
      ...values,
      permissions: mapIdList(values.permissions),
      users: mapIdList(values.users),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {}
      : {
          ...roleEntity,
          permissions: roleEntity?.permissions?.map(e => e.id.toString()),
          users: roleEntity?.users?.map(e => e.id.toString()),
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="userServiceApp.userServiceRole.home.createOrEditLabel" data-cy="RoleCreateUpdateHeading">
            <Translate contentKey="userServiceApp.userServiceRole.home.createOrEditLabel">Create or edit a Role</Translate>
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew ? (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="role-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('userServiceApp.userServiceRole.name')}
                id="role-name"
                name="name"
                data-cy="name"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  minLength: { value: 4, message: translate('entity.validation.minlength', { min: 4 }) },
                  maxLength: { value: 30, message: translate('entity.validation.maxlength', { max: 30 }) },
                }}
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceRole.description')}
                id="role-description"
                name="description"
                data-cy="description"
                type="text"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceRole.isDefault')}
                id="role-isDefault"
                name="isDefault"
                data-cy="isDefault"
                check
                type="checkbox"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceRole.level')}
                id="role-level"
                name="level"
                data-cy="level"
                type="text"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceRole.createdAt')}
                id="role-createdAt"
                name="createdAt"
                data-cy="createdAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceRole.updatedAt')}
                id="role-updatedAt"
                name="updatedAt"
                data-cy="updatedAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceRole.deletedAt')}
                id="role-deletedAt"
                name="deletedAt"
                data-cy="deletedAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceRole.permissions')}
                id="role-permissions"
                data-cy="permissions"
                type="select"
                multiple
                name="permissions"
              >
                <option value="" key="0" />
                {permissions
                  ? permissions.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <ValidatedField
                label={translate('userServiceApp.userServiceRole.users')}
                id="role-users"
                data-cy="users"
                type="select"
                multiple
                name="users"
              >
                <option value="" key="0" />
                {users
                  ? users.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/userservice/role" replace color="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">
                  <Translate contentKey="entity.action.back">Back</Translate>
                </span>
              </Button>
              &nbsp;
              <Button color="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp;
                <Translate contentKey="entity.action.save">Save</Translate>
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default RoleUpdate;
