import dayjs from 'dayjs';
import { IPermission } from 'app/shared/model/userService/permission.model';

export interface IModule {
  id?: number;
  name?: string;
  description?: string | null;
  createdAt?: dayjs.Dayjs | null;
  updatedAt?: dayjs.Dayjs | null;
  deletedAt?: dayjs.Dayjs | null;
  permissions?: IPermission[] | null;
}

export const defaultValue: Readonly<IModule> = {};
