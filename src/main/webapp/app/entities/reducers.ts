import module from 'app/entities/userService/module/module.reducer';
import permission from 'app/entities/userService/permission/permission.reducer';
import role from 'app/entities/userService/role/role.reducer';
import user from 'app/entities/userService/user/user.reducer';
/* jhipster-needle-add-reducer-import - JHipster will add reducer here */

const entitiesReducers = {
  module,
  permission,
  role,
  user,
  /* jhipster-needle-add-reducer-combine - JHipster will add reducer here */
};

export default entitiesReducers;
