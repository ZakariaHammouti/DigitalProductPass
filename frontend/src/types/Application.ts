import type {AppUser} from "./AppUser.ts";

export type Application = {
    id: string;
    username: string;
    email: string;
    company: string;
    role: AppUser['role'];
    createdAt: string;
    verificationStatus: 'VERIFIED' | 'UNVERIFIED';
    vatId: string,
    commercialRegisterNumber: string,
    registerCourt: string;
    earNumber?: string
}
