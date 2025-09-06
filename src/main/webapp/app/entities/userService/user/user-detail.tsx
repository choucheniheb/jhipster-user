import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './user.reducer';

export const UserDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const userEntity = useAppSelector(state => state.userservice.user.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="userDetailsHeading">
          <Translate contentKey="userServiceApp.userServiceUser.detail.title">User</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{userEntity.id}</dd>
          <dt>
            <span id="firstName">
              <Translate contentKey="userServiceApp.userServiceUser.firstName">First Name</Translate>
            </span>
          </dt>
          <dd>{userEntity.firstName}</dd>
          <dt>
            <span id="lastName">
              <Translate contentKey="userServiceApp.userServiceUser.lastName">Last Name</Translate>
            </span>
          </dt>
          <dd>{userEntity.lastName}</dd>
          <dt>
            <span id="profileImageUrl">
              <Translate contentKey="userServiceApp.userServiceUser.profileImageUrl">Profile Image Url</Translate>
            </span>
          </dt>
          <dd>{userEntity.profileImageUrl}</dd>
          <dt>
            <span id="mail">
              <Translate contentKey="userServiceApp.userServiceUser.mail">Mail</Translate>
            </span>
          </dt>
          <dd>{userEntity.mail}</dd>
          <dt>
            <span id="phoneNumber">
              <Translate contentKey="userServiceApp.userServiceUser.phoneNumber">Phone Number</Translate>
            </span>
          </dt>
          <dd>{userEntity.phoneNumber}</dd>
          <dt>
            <span id="password">
              <Translate contentKey="userServiceApp.userServiceUser.password">Password</Translate>
            </span>
          </dt>
          <dd>{userEntity.password}</dd>
          <dt>
            <span id="oldPassword">
              <Translate contentKey="userServiceApp.userServiceUser.oldPassword">Old Password</Translate>
            </span>
          </dt>
          <dd>{userEntity.oldPassword}</dd>
          <dt>
            <span id="lastLoginAt">
              <Translate contentKey="userServiceApp.userServiceUser.lastLoginAt">Last Login At</Translate>
            </span>
          </dt>
          <dd>
            {userEntity.lastLoginAt ? <TextFormat value={userEntity.lastLoginAt} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}
          </dd>
          <dt>
            <span id="isActive">
              <Translate contentKey="userServiceApp.userServiceUser.isActive">Is Active</Translate>
            </span>
          </dt>
          <dd>{userEntity.isActive ? 'true' : 'false'}</dd>
          <dt>
            <span id="isVerified">
              <Translate contentKey="userServiceApp.userServiceUser.isVerified">Is Verified</Translate>
            </span>
          </dt>
          <dd>{userEntity.isVerified ? 'true' : 'false'}</dd>
          <dt>
            <span id="verificationToken">
              <Translate contentKey="userServiceApp.userServiceUser.verificationToken">Verification Token</Translate>
            </span>
          </dt>
          <dd>{userEntity.verificationToken}</dd>
          <dt>
            <span id="resetToken">
              <Translate contentKey="userServiceApp.userServiceUser.resetToken">Reset Token</Translate>
            </span>
          </dt>
          <dd>{userEntity.resetToken}</dd>
          <dt>
            <span id="resetTokenExpiry">
              <Translate contentKey="userServiceApp.userServiceUser.resetTokenExpiry">Reset Token Expiry</Translate>
            </span>
          </dt>
          <dd>
            {userEntity.resetTokenExpiry ? (
              <TextFormat value={userEntity.resetTokenExpiry} type="date" format={APP_LOCAL_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <span id="twoFactorCode">
              <Translate contentKey="userServiceApp.userServiceUser.twoFactorCode">Two Factor Code</Translate>
            </span>
          </dt>
          <dd>{userEntity.twoFactorCode}</dd>
          <dt>
            <span id="twoFactorExpiry">
              <Translate contentKey="userServiceApp.userServiceUser.twoFactorExpiry">Two Factor Expiry</Translate>
            </span>
          </dt>
          <dd>
            {userEntity.twoFactorExpiry ? (
              <TextFormat value={userEntity.twoFactorExpiry} type="date" format={APP_LOCAL_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <span id="createdAt">
              <Translate contentKey="userServiceApp.userServiceUser.createdAt">Created At</Translate>
            </span>
          </dt>
          <dd>{userEntity.createdAt ? <TextFormat value={userEntity.createdAt} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}</dd>
          <dt>
            <span id="updatedAt">
              <Translate contentKey="userServiceApp.userServiceUser.updatedAt">Updated At</Translate>
            </span>
          </dt>
          <dd>{userEntity.updatedAt ? <TextFormat value={userEntity.updatedAt} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}</dd>
          <dt>
            <span id="deletedAt">
              <Translate contentKey="userServiceApp.userServiceUser.deletedAt">Deleted At</Translate>
            </span>
          </dt>
          <dd>{userEntity.deletedAt ? <TextFormat value={userEntity.deletedAt} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}</dd>
          <dt>
            <Translate contentKey="userServiceApp.userServiceUser.roles">Roles</Translate>
          </dt>
          <dd>
            {userEntity.roles
              ? userEntity.roles.map((val, i) => (
                  <span key={val.id}>
                    <a>{val.id}</a>
                    {userEntity.roles && i === userEntity.roles.length - 1 ? '' : ', '}
                  </span>
                ))
              : null}
          </dd>
        </dl>
        <Button tag={Link} to="/userservice/user" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/userservice/user/${userEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default UserDetail;
