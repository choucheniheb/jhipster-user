import dayjs from 'dayjs';
import { IModule } from 'app/shared/model/userService/module.model';
import { IRole } from 'app/shared/model/userService/role.model';

export interface IPermission {
  id?: number;
  name?: string;
  description?: string | null;
  action?: string;
  createdAt?: dayjs.Dayjs | null;
  updatedAt?: dayjs.Dayjs | null;
  deletedAt?: dayjs.Dayjs | null;
  modules?: IModule[] | null;
  roles?: IRole[] | null;
}

export const defaultValue: Readonly<IPermission> = {};
