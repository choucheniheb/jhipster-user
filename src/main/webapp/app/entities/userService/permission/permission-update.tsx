import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { mapIdList } from 'app/shared/util/entity-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getModules } from 'app/entities/userService/module/module.reducer';
import { getEntities as getRoles } from 'app/entities/userService/role/role.reducer';
import { createEntity, getEntity, reset, updateEntity } from './permission.reducer';

export const PermissionUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const modules = useAppSelector(state => state.userservice.module.entities);
  const roles = useAppSelector(state => state.userservice.role.entities);
  const permissionEntity = useAppSelector(state => state.userservice.permission.entity);
  const loading = useAppSelector(state => state.userservice.permission.loading);
  const updating = useAppSelector(state => state.userservice.permission.updating);
  const updateSuccess = useAppSelector(state => state.userservice.permission.updateSuccess);

  const handleClose = () => {
    navigate(`/userservice/permission${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getModules({}));
    dispatch(getRoles({}));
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

    const entity = {
      ...permissionEntity,
      ...values,
      modules: mapIdList(values.modules),
      roles: mapIdList(values.roles),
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
          ...permissionEntity,
          modules: permissionEntity?.modules?.map(e => e.id.toString()),
          roles: permissionEntity?.roles?.map(e => e.id.toString()),
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="userServiceApp.userServicePermission.home.createOrEditLabel" data-cy="PermissionCreateUpdateHeading">
            <Translate contentKey="userServiceApp.userServicePermission.home.createOrEditLabel">Create or edit a Permission</Translate>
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
                  id="permission-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('userServiceApp.userServicePermission.name')}
                id="permission-name"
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
                label={translate('userServiceApp.userServicePermission.description')}
                id="permission-description"
                name="description"
                data-cy="description"
                type="text"
              />
              <ValidatedField
                label={translate('userServiceApp.userServicePermission.action')}
                id="permission-action"
                name="action"
                data-cy="action"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  minLength: { value: 3, message: translate('entity.validation.minlength', { min: 3 }) },
                  maxLength: { value: 30, message: translate('entity.validation.maxlength', { max: 30 }) },
                }}
              />
              <ValidatedField
                label={translate('userServiceApp.userServicePermission.createdAt')}
                id="permission-createdAt"
                name="createdAt"
                data-cy="createdAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServicePermission.updatedAt')}
                id="permission-updatedAt"
                name="updatedAt"
                data-cy="updatedAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServicePermission.deletedAt')}
                id="permission-deletedAt"
                name="deletedAt"
                data-cy="deletedAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServicePermission.modules')}
                id="permission-modules"
                data-cy="modules"
                type="select"
                multiple
                name="modules"
              >
                <option value="" key="0" />
                {modules
                  ? modules.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <ValidatedField
                label={translate('userServiceApp.userServicePermission.roles')}
                id="permission-roles"
                data-cy="roles"
                type="select"
                multiple
                name="roles"
              >
                <option value="" key="0" />
                {roles
                  ? roles.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/userservice/permission" replace color="info">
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

export default PermissionUpdate;
