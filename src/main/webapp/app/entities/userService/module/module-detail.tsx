import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './module.reducer';

export const ModuleDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const moduleEntity = useAppSelector(state => state.userservice.module.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="moduleDetailsHeading">
          <Translate contentKey="userServiceApp.userServiceModule.detail.title">Module</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{moduleEntity.id}</dd>
          <dt>
            <span id="name">
              <Translate contentKey="userServiceApp.userServiceModule.name">Name</Translate>
            </span>
          </dt>
          <dd>{moduleEntity.name}</dd>
          <dt>
            <span id="description">
              <Translate contentKey="userServiceApp.userServiceModule.description">Description</Translate>
            </span>
          </dt>
          <dd>{moduleEntity.description}</dd>
          <dt>
            <span id="createdAt">
              <Translate contentKey="userServiceApp.userServiceModule.createdAt">Created At</Translate>
            </span>
          </dt>
          <dd>
            {moduleEntity.createdAt ? <TextFormat value={moduleEntity.createdAt} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}
          </dd>
          <dt>
            <span id="updatedAt">
              <Translate contentKey="userServiceApp.userServiceModule.updatedAt">Updated At</Translate>
            </span>
          </dt>
          <dd>
            {moduleEntity.updatedAt ? <TextFormat value={moduleEntity.updatedAt} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}
          </dd>
          <dt>
            <span id="deletedAt">
              <Translate contentKey="userServiceApp.userServiceModule.deletedAt">Deleted At</Translate>
            </span>
          </dt>
          <dd>
            {moduleEntity.deletedAt ? <TextFormat value={moduleEntity.deletedAt} type="date" format={APP_LOCAL_DATE_FORMAT} /> : null}
          </dd>
          <dt>
            <Translate contentKey="userServiceApp.userServiceModule.permissions">Permissions</Translate>
          </dt>
          <dd>
            {moduleEntity.permissions
              ? moduleEntity.permissions.map((val, i) => (
                  <span key={val.id}>
                    <a>{val.id}</a>
                    {moduleEntity.permissions && i === moduleEntity.permissions.length - 1 ? '' : ', '}
                  </span>
                ))
              : null}
          </dd>
        </dl>
        <Button tag={Link} to="/userservice/module" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/userservice/module/${moduleEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ModuleDetail;
