import React, { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Button, Col, Form, FormGroup, Input, InputGroup, Row, Table } from 'reactstrap';
import { JhiItemCount, JhiPagination, TextFormat, Translate, getPaginationState, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { ASC, DESC, ITEMS_PER_PAGE, SORT } from 'app/shared/util/pagination.constants';
import { overridePaginationStateWithQueryParams } from 'app/shared/util/entity-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities, searchEntities } from './user.reducer';

export const User = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [search, setSearch] = useState('');
  const [paginationState, setPaginationState] = useState(
    overridePaginationStateWithQueryParams(getPaginationState(pageLocation, ITEMS_PER_PAGE, 'id'), pageLocation.search),
  );

  const userList = useAppSelector(state => state.userservice.user.entities);
  const loading = useAppSelector(state => state.userservice.user.loading);
  const totalItems = useAppSelector(state => state.userservice.user.totalItems);

  const getAllEntities = () => {
    if (search) {
      dispatch(
        searchEntities({
          query: search,
          page: paginationState.activePage - 1,
          size: paginationState.itemsPerPage,
          sort: `${paginationState.sort},${paginationState.order}`,
        }),
      );
    } else {
      dispatch(
        getEntities({
          page: paginationState.activePage - 1,
          size: paginationState.itemsPerPage,
          sort: `${paginationState.sort},${paginationState.order}`,
        }),
      );
    }
  };

  const startSearching = e => {
    if (search) {
      setPaginationState({
        ...paginationState,
        activePage: 1,
      });
      dispatch(
        searchEntities({
          query: search,
          page: paginationState.activePage - 1,
          size: paginationState.itemsPerPage,
          sort: `${paginationState.sort},${paginationState.order}`,
        }),
      );
    }
    e.preventDefault();
  };

  const clear = () => {
    setSearch('');
    setPaginationState({
      ...paginationState,
      activePage: 1,
    });
    dispatch(getEntities({}));
  };

  const handleSearch = event => setSearch(event.target.value);

  const sortEntities = () => {
    getAllEntities();
    const endURL = `?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`;
    if (pageLocation.search !== endURL) {
      navigate(`${pageLocation.pathname}${endURL}`);
    }
  };

  useEffect(() => {
    sortEntities();
  }, [paginationState.activePage, paginationState.order, paginationState.sort, search]);

  useEffect(() => {
    const params = new URLSearchParams(pageLocation.search);
    const page = params.get('page');
    const sort = params.get(SORT);
    if (page && sort) {
      const sortSplit = sort.split(',');
      setPaginationState({
        ...paginationState,
        activePage: +page,
        sort: sortSplit[0],
        order: sortSplit[1],
      });
    }
  }, [pageLocation.search]);

  const sort = p => () => {
    setPaginationState({
      ...paginationState,
      order: paginationState.order === ASC ? DESC : ASC,
      sort: p,
    });
  };

  const handlePagination = currentPage =>
    setPaginationState({
      ...paginationState,
      activePage: currentPage,
    });

  const handleSyncList = () => {
    sortEntities();
  };

  const getSortIconByFieldName = (fieldName: string) => {
    const sortFieldName = paginationState.sort;
    const order = paginationState.order;
    if (sortFieldName !== fieldName) {
      return faSort;
    }
    return order === ASC ? faSortUp : faSortDown;
  };

  return (
    <div>
      <h2 id="user-heading" data-cy="UserHeading">
        <Translate contentKey="userServiceApp.userServiceUser.home.title">Users</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" color="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="userServiceApp.userServiceUser.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/userservice/user/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="userServiceApp.userServiceUser.home.createLabel">Create new User</Translate>
          </Link>
        </div>
      </h2>
      <Row>
        <Col sm="12">
          <Form onSubmit={startSearching}>
            <FormGroup>
              <InputGroup>
                <Input
                  type="text"
                  name="search"
                  defaultValue={search}
                  onChange={handleSearch}
                  placeholder={translate('userServiceApp.userServiceUser.home.search')}
                />
                <Button className="input-group-addon">
                  <FontAwesomeIcon icon="search" />
                </Button>
                <Button type="reset" className="input-group-addon" onClick={clear}>
                  <FontAwesomeIcon icon="trash" />
                </Button>
              </InputGroup>
            </FormGroup>
          </Form>
        </Col>
      </Row>
      <div className="table-responsive">
        {userList && userList.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="userServiceApp.userServiceUser.id">ID</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('firstName')}>
                  <Translate contentKey="userServiceApp.userServiceUser.firstName">First Name</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('firstName')} />
                </th>
                <th className="hand" onClick={sort('lastName')}>
                  <Translate contentKey="userServiceApp.userServiceUser.lastName">Last Name</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('lastName')} />
                </th>
                <th className="hand" onClick={sort('profileImageUrl')}>
                  <Translate contentKey="userServiceApp.userServiceUser.profileImageUrl">Profile Image Url</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('profileImageUrl')} />
                </th>
                <th className="hand" onClick={sort('mail')}>
                  <Translate contentKey="userServiceApp.userServiceUser.mail">Mail</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('mail')} />
                </th>
                <th className="hand" onClick={sort('phoneNumber')}>
                  <Translate contentKey="userServiceApp.userServiceUser.phoneNumber">Phone Number</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('phoneNumber')} />
                </th>
                <th className="hand" onClick={sort('password')}>
                  <Translate contentKey="userServiceApp.userServiceUser.password">Password</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('password')} />
                </th>
                <th className="hand" onClick={sort('oldPassword')}>
                  <Translate contentKey="userServiceApp.userServiceUser.oldPassword">Old Password</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('oldPassword')} />
                </th>
                <th className="hand" onClick={sort('lastLoginAt')}>
                  <Translate contentKey="userServiceApp.userServiceUser.lastLoginAt">Last Login At</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('lastLoginAt')} />
                </th>
                <th className="hand" onClick={sort('isActive')}>
                  <Translate contentKey="userServiceApp.userServiceUser.isActive">Is Active</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('isActive')} />
                </th>
                <th className="hand" onClick={sort('isVerified')}>
                  <Translate contentKey="userServiceApp.userServiceUser.isVerified">Is Verified</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('isVerified')} />
                </th>
                <th className="hand" onClick={sort('verificationToken')}>
                  <Translate contentKey="userServiceApp.userServiceUser.verificationToken">Verification Token</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('verificationToken')} />
                </th>
                <th className="hand" onClick={sort('resetToken')}>
                  <Translate contentKey="userServiceApp.userServiceUser.resetToken">Reset Token</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('resetToken')} />
                </th>
                <th className="hand" onClick={sort('resetTokenExpiry')}>
                  <Translate contentKey="userServiceApp.userServiceUser.resetTokenExpiry">Reset Token Expiry</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('resetTokenExpiry')} />
                </th>
                <th className="hand" onClick={sort('twoFactorCode')}>
                  <Translate contentKey="userServiceApp.userServiceUser.twoFactorCode">Two Factor Code</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('twoFactorCode')} />
                </th>
                <th className="hand" onClick={sort('twoFactorExpiry')}>
                  <Translate contentKey="userServiceApp.userServiceUser.twoFactorExpiry">Two Factor Expiry</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('twoFactorExpiry')} />
                </th>
                <th className="hand" onClick={sort('createdAt')}>
                  <Translate contentKey="userServiceApp.userServiceUser.createdAt">Created At</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('createdAt')} />
                </th>
                <th className="hand" onClick={sort('updatedAt')}>
                  <Translate contentKey="userServiceApp.userServiceUser.updatedAt">Updated At</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('updatedAt')} />
                </th>
                <th className="hand" onClick={sort('deletedAt')}>
                  <Translate contentKey="userServiceApp.userServiceUser.deletedAt">Deleted At</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('deletedAt')} />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {userList.map((user, i) => (
                <tr key={`entity-${i}`} data-cy="entityTable">
                  <td>
                    <Button tag={Link} to={`/userservice/user/${user.id}`} color="link" size="sm">
                      {user.id}
                    </Button>
                  </td>
                  <td>{user.firstName}</td>
                  <td>{user.lastName}</td>
                  <td>{user.profileImageUrl}</td>
                  <td>{user.mail}</td>
                  <td>{user.phoneNumber}</td>
                  <td>{user.password}</td>
                  <td>{user.oldPassword}</td>
                  <td>{user.lastLoginAt ? <TextFormat type="date" value={user.lastLoginAt} format={APP_LOCAL_DATE_FORMAT} /> : null}</td>
                  <td>{user.isActive ? 'true' : 'false'}</td>
                  <td>{user.isVerified ? 'true' : 'false'}</td>
                  <td>{user.verificationToken}</td>
                  <td>{user.resetToken}</td>
                  <td>
                    {user.resetTokenExpiry ? <TextFormat type="date" value={user.resetTokenExpiry} format={APP_LOCAL_DATE_FORMAT} /> : null}
                  </td>
                  <td>{user.twoFactorCode}</td>
                  <td>
                    {user.twoFactorExpiry ? <TextFormat type="date" value={user.twoFactorExpiry} format={APP_LOCAL_DATE_FORMAT} /> : null}
                  </td>
                  <td>{user.createdAt ? <TextFormat type="date" value={user.createdAt} format={APP_LOCAL_DATE_FORMAT} /> : null}</td>
                  <td>{user.updatedAt ? <TextFormat type="date" value={user.updatedAt} format={APP_LOCAL_DATE_FORMAT} /> : null}</td>
                  <td>{user.deletedAt ? <TextFormat type="date" value={user.deletedAt} format={APP_LOCAL_DATE_FORMAT} /> : null}</td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button tag={Link} to={`/userservice/user/${user.id}`} color="info" size="sm" data-cy="entityDetailsButton">
                        <FontAwesomeIcon icon="eye" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.view">View</Translate>
                        </span>
                      </Button>
                      <Button
                        tag={Link}
                        to={`/userservice/user/${user.id}/edit?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`}
                        color="primary"
                        size="sm"
                        data-cy="entityEditButton"
                      >
                        <FontAwesomeIcon icon="pencil-alt" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.edit">Edit</Translate>
                        </span>
                      </Button>
                      <Button
                        onClick={() =>
                          (window.location.href = `/userservice/user/${user.id}/delete?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`)
                        }
                        color="danger"
                        size="sm"
                        data-cy="entityDeleteButton"
                      >
                        <FontAwesomeIcon icon="trash" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.delete">Delete</Translate>
                        </span>
                      </Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        ) : (
          !loading && (
            <div className="alert alert-warning">
              <Translate contentKey="userServiceApp.userServiceUser.home.notFound">No Users found</Translate>
            </div>
          )
        )}
      </div>
      {totalItems ? (
        <div className={userList && userList.length > 0 ? '' : 'd-none'}>
          <div className="justify-content-center d-flex">
            <JhiItemCount page={paginationState.activePage} total={totalItems} itemsPerPage={paginationState.itemsPerPage} i18nEnabled />
          </div>
          <div className="justify-content-center d-flex">
            <JhiPagination
              activePage={paginationState.activePage}
              onSelect={handlePagination}
              maxButtons={5}
              itemsPerPage={paginationState.itemsPerPage}
              totalItems={totalItems}
            />
          </div>
        </div>
      ) : (
        ''
      )}
    </div>
  );
};

export default User;
