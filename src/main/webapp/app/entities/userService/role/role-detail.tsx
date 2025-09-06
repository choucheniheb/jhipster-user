import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './role.reducer';

export const RoleDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const roleEntity = useAppSelector(state => state.userservice.role.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="roleDetailsHeading">
          <Translate contentKey="userServiceApp.userServiceRole.detail.title">Role</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{roleEntity.id}</dd>
          <dt>
            <span id="name">
              <Translate contentKey="userServiceApp.userServiceRole.name">Name</Translate>
            </span>
          </dt>
          <dd>{roleEntity.name}</dd>
          <dt>
            <span id="description">
              <Translate contentKey="userServiceApp.userServiceRole.description">Description</Translate>
            </span>
          </dt>
          <dd>{roleEntity.description}</dd>
          <dt>
            <span id="isDefault">
              <Translate contentKey="userServiceApp.userServiceRole.isDefault">Is Default</Translate>
            </span>
          </dt>
          <dd>{roleEntity.isDefault ? 'true' : 'false'}</dd>
          <dt>
            <span id="level">
              <Translate contentKey="userServiceApp.userServiceRole.level">Level</Translate>
            </span>
          </dt>
          <dd>{roleEntity.level}</dd>
          <dt>
            <span id="createdAt">
              <Translate contentKey="userServiceApp.userServiceRole.createdAt">Created At</Translate>
            </span>
          </dt>
          <dd>{roleEntity.createdAt ? <TextFormat value={roleEntity.createdAt} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}</dd>
          <dt>
            <span id="updatedAt">
              <Translate contentKey="userServiceApp.userServiceRole.updatedAt">Updated At</Translate>
            </span>
          </dt>
          <dd>{roleEntity.updatedAt ? <TextFormat value={roleEntity.updatedAt} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}</dd>
          <dt>
            <span id="deletedAt">
              <Translate contentKey="userServiceApp.userServiceRole.deletedAt">Deleted At</Translate>
            </span>
          </dt>
          <dd>{roleEntity.deletedAt ? <TextFormat value={roleEntity.deletedAt} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}</dd>
          <dt>
            <Translate contentKey="userServiceApp.userServiceRole.permissions">Permissions</Translate>
          </dt>
          <dd>
            {roleEntity.permissions
              ? roleEntity.permissions.map((val, i) => (
                  <span key={val.id}>
                    <a>{val.id}</a>
                    {roleEntity.permissions && i === roleEntity.permissions.length - 1 ? '' : ', '}
                  </span>
                ))
              : null}
          </dd>
          <dt>
            <Translate contentKey="userServiceApp.userServiceRole.users">Users</Translate>
          </dt>
          <dd>
            {roleEntity.users
              ? roleEntity.users.map((val, i) => (
                  <span key={val.id}>
                    <a>{val.id}</a>
                    {roleEntity.users && i === roleEntity.users.length - 1 ? '' : ', '}
                  </span>
                ))
              : null}
          </dd>
        </dl>
        <Button tag={Link} to="/userservice/role" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/userservice/role/${roleEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default RoleDetail;
