import type {AppUser} from "./AppUser.ts";

export type UserResponse = {
    id: string;
    username: string;
    role: AppUser['role'];
    email: string | null; //null für admin
    company: string | null; // null für admin, hat keine Firma
    accountStatus: AppUser['accountStatus'];
    verificationStatus: AppUser['verificationStatus'];
    lastLoginAt: string | null;
}
