import dayjs from 'dayjs';
import { IRole } from 'app/shared/model/userService/role.model';

export interface IUser {
  id?: number;
  firstName?: string;
  lastName?: string;
  profileImageUrl?: string | null;
  mail?: string | null;
  phoneNumber?: string;
  password?: string;
  oldPassword?: string | null;
  lastLoginAt?: dayjs.Dayjs | null;
  isActive?: boolean;
  isVerified?: boolean | null;
  verificationToken?: string | null;
  resetToken?: string | null;
  resetTokenExpiry?: dayjs.Dayjs | null;
  twoFactorCode?: string | null;
  twoFactorExpiry?: dayjs.Dayjs | null;
  createdAt?: dayjs.Dayjs | null;
  updatedAt?: dayjs.Dayjs | null;
  deletedAt?: dayjs.Dayjs | null;
  roles?: IRole[] | null;
}

export const defaultValue: Readonly<IUser> = {
  isActive: false,
  isVerified: false,
};
