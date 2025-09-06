import React, { useEffect } from 'react';
import { Translate } from 'react-jhipster'; // eslint-disable-line

import MenuItem from 'app/shared/layout/menus/menu-item'; // eslint-disable-line
import { addTranslationSourcePrefix } from 'app/shared/reducers/locale';
import { useAppDispatch, useAppSelector } from 'app/config/store';

const EntitiesMenu = () => {
  const lastChange = useAppSelector(state => state.locale.lastChange);
  const dispatch = useAppDispatch();
  useEffect(() => {
    dispatch(addTranslationSourcePrefix('services/userservice/'));
  }, [lastChange]);

  return (
    <>
      {/* prettier-ignore */}
      <MenuItem icon="asterisk" to="/userservice/module">
        <Translate contentKey="global.menu.entities.userServiceModule" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/userservice/permission">
        <Translate contentKey="global.menu.entities.userServicePermission" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/userservice/role">
        <Translate contentKey="global.menu.entities.userServiceRole" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/userservice/user">
        <Translate contentKey="global.menu.entities.userServiceUser" />
      </MenuItem>
      {/* jhipster-needle-add-entity-to-menu - JHipster will add entities to the menu here */}
    </>
  );
};

export default EntitiesMenu;
