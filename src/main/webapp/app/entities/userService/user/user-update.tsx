import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { mapIdList } from 'app/shared/util/entity-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getRoles } from 'app/entities/userService/role/role.reducer';
import { createEntity, getEntity, reset, updateEntity } from './user.reducer';

export const UserUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const roles = useAppSelector(state => state.userservice.role.entities);
  const userEntity = useAppSelector(state => state.userservice.user.entity);
  const loading = useAppSelector(state => state.userservice.user.loading);
  const updating = useAppSelector(state => state.userservice.user.updating);
  const updateSuccess = useAppSelector(state => state.userservice.user.updateSuccess);

  const handleClose = () => {
    navigate(`/userservice/user${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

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
      ...userEntity,
      ...values,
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
          ...userEntity,
          roles: userEntity?.roles?.map(e => e.id.toString()),
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="userServiceApp.userServiceUser.home.createOrEditLabel" data-cy="UserCreateUpdateHeading">
            <Translate contentKey="userServiceApp.userServiceUser.home.createOrEditLabel">Create or edit a User</Translate>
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
                  id="user-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.firstName')}
                id="user-firstName"
                name="firstName"
                data-cy="firstName"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.lastName')}
                id="user-lastName"
                name="lastName"
                data-cy="lastName"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.profileImageUrl')}
                id="user-profileImageUrl"
                name="profileImageUrl"
                data-cy="profileImageUrl"
                type="text"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.mail')}
                id="user-mail"
                name="mail"
                data-cy="mail"
                type="text"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.phoneNumber')}
                id="user-phoneNumber"
                name="phoneNumber"
                data-cy="phoneNumber"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.password')}
                id="user-password"
                name="password"
                data-cy="password"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                  minLength: { value: 8, message: translate('entity.validation.minlength', { min: 8 }) },
                  maxLength: { value: 32, message: translate('entity.validation.maxlength', { max: 32 }) },
                  pattern: { value: /^[a-zA-Z0-9]*$/, message: translate('entity.validation.pattern', { pattern: '^[a-zA-Z0-9]*$' }) },
                }}
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.oldPassword')}
                id="user-oldPassword"
                name="oldPassword"
                data-cy="oldPassword"
                type="text"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.lastLoginAt')}
                id="user-lastLoginAt"
                name="lastLoginAt"
                data-cy="lastLoginAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.isActive')}
                id="user-isActive"
                name="isActive"
                data-cy="isActive"
                check
                type="checkbox"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.isVerified')}
                id="user-isVerified"
                name="isVerified"
                data-cy="isVerified"
                check
                type="checkbox"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.verificationToken')}
                id="user-verificationToken"
                name="verificationToken"
                data-cy="verificationToken"
                type="text"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.resetToken')}
                id="user-resetToken"
                name="resetToken"
                data-cy="resetToken"
                type="text"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.resetTokenExpiry')}
                id="user-resetTokenExpiry"
                name="resetTokenExpiry"
                data-cy="resetTokenExpiry"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.twoFactorCode')}
                id="user-twoFactorCode"
                name="twoFactorCode"
                data-cy="twoFactorCode"
                type="text"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.twoFactorExpiry')}
                id="user-twoFactorExpiry"
                name="twoFactorExpiry"
                data-cy="twoFactorExpiry"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.createdAt')}
                id="user-createdAt"
                name="createdAt"
                data-cy="createdAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.updatedAt')}
                id="user-updatedAt"
                name="updatedAt"
                data-cy="updatedAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.deletedAt')}
                id="user-deletedAt"
                name="deletedAt"
                data-cy="deletedAt"
                type="date"
              />
              <ValidatedField
                label={translate('userServiceApp.userServiceUser.roles')}
                id="user-roles"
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
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/userservice/user" replace color="info">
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

export default UserUpdate;
