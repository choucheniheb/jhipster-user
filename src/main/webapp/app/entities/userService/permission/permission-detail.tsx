import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './permission.reducer';

export const PermissionDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const permissionEntity = useAppSelector(state => state.userservice.permission.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="permissionDetailsHeading">
          <Translate contentKey="userServiceApp.userServicePermission.detail.title">Permission</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{permissionEntity.id}</dd>
          <dt>
            <span id="name">
              <Translate contentKey="userServiceApp.userServicePermission.name">Name</Translate>
            </span>
          </dt>
          <dd>{permissionEntity.name}</dd>
          <dt>
            <span id="description">
              <Translate contentKey="userServiceApp.userServicePermission.description">Description</Translate>
            </span>
          </dt>
          <dd>{permissionEntity.description}</dd>
          <dt>
            <span id="action">
              <Translate contentKey="userServiceApp.userServicePermission.action">Action</Translate>
            </span>
          </dt>
          <dd>{permissionEntity.action}</dd>
          <dt>
            <span id="createdAt">
              <Translate contentKey="userServiceApp.userServicePermission.createdAt">Created At</Translate>
            </span>
          </dt>
          <dd>
            {permissionEntity.createdAt ? (
              <TextFormat value={permissionEntity.createdAt} type="date" format={APP_LOCAL_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <span id="updatedAt">
              <Translate contentKey="userServiceApp.userServicePermission.updatedAt">Updated At</Translate>
            </span>
          </dt>
          <dd>
            {permissionEntity.updatedAt ? (
              <TextFormat value={permissionEntity.updatedAt} type="date" format={APP_LOCAL_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <span id="deletedAt">
              <Translate contentKey="userServiceApp.userServicePermission.deletedAt">Deleted At</Translate>
            </span>
          </dt>
          <dd>
            {permissionEntity.deletedAt ? (
              <TextFormat value={permissionEntity.deletedAt} type="date" format={APP_LOCAL_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <Translate contentKey="userServiceApp.userServicePermission.modules">Modules</Translate>
          </dt>
          <dd>
            {permissionEntity.modules
              ? permissionEntity.modules.map((val, i) => (
                  <span key={val.id}>
                    <a>{val.id}</a>
                    {permissionEntity.modules && i === permissionEntity.modules.length - 1 ? '' : ', '}
                  </span>
                ))
              : null}
          </dd>
          <dt>
            <Translate contentKey="userServiceApp.userServicePermission.roles">Roles</Translate>
          </dt>
          <dd>
            {permissionEntity.roles
              ? permissionEntity.roles.map((val, i) => (
                  <span key={val.id}>
                    <a>{val.id}</a>
                    {permissionEntity.roles && i === permissionEntity.roles.length - 1 ? '' : ', '}
                  </span>
                ))
              : null}
          </dd>
        </dl>
        <Button tag={Link} to="/userservice/permission" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/userservice/permission/${permissionEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default PermissionDetail;
