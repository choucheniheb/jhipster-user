import dayjs from 'dayjs';
import { IPermission } from 'app/shared/model/userService/permission.model';
import { IUser } from 'app/shared/model/userService/user.model';

export interface IRole {
  id?: number;
  name?: string;
  description?: string | null;
  isDefault?: boolean | null;
  level?: number | null;
  createdAt?: dayjs.Dayjs | null;
  updatedAt?: dayjs.Dayjs | null;
  deletedAt?: dayjs.Dayjs | null;
  permissions?: IPermission[] | null;
  users?: IUser[] | null;
}

export const defaultValue: Readonly<IRole> = {
  isDefault: false,
};
