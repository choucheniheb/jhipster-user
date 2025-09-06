import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { mapIdList } from 'app/shared/util/entity-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getPermissions } from 'app/entities/userService/permission/permission.reducer';
import { createEntity, getEntity, reset, updateEntity } from './module.reducer';

export const ModuleUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const permissions = useAppSelector(state => state.userservice.permission.entities);
  const moduleEntity = useAppSelector(state => state.userservice.module.entity);
  const loading = useAppSelector(state => state.userservice.module.loading);
  const updating = useAppSelector(state => state.userservice.module.updating);
  const updateSuccess = useAppSelector(state => state.userservice.module.updateSuccess);

  const handleClose = () => {
    navigate(`/userservice/module${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getPermissions({}));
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
      ...moduleEntity,
      ...values,
      permissions: mapIdList(values.permissions),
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
          ...moduleEntity,
          permissions: moduleEntity?.permissions?.map(e => e.id.toString()),
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="userServiceApp.userServiceModule.home.createOrEditLabel" data-cy="ModuleCreateUpdateHeading">
            <Translate contentKey="userServiceApp.userServiceModule.home.createOrEditLabel">Create or edit a Module</Translate>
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
                  id="module-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('userServiceApp.userServiceModule.name')}
                id="module-name"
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
                label={translate('userServiceApp.userServiceModule.description')}
                id="module-description"
                name="description"
                data-cy="description"
                type="text"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceModule.createdAt')}
                id="module-createdAt"
                name="createdAt"
                data-cy="createdAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceModule.updatedAt')}
                id="module-updatedAt"
                name="updatedAt"
                data-cy="updatedAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceModule.deletedAt')}
                id="module-deletedAt"
                name="deletedAt"
                data-cy="deletedAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceModule.permissions')}
                id="module-permissions"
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
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/userservice/module" replace color="info">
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

export default ModuleUpdate;
