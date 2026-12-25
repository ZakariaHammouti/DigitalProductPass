export type AppUser = {
    username: string;
    role: 'ADMIN' | 'MANUFACTURER' | 'RECYCLER' | 'AUTHORITY' | 'SECOND_LIFE';
    email: string | null; //null für admin
    company: string | null; // null für admin, hat keine Firma
    accountStatus: 'ACTIVE' | 'PENDING' | 'REJECTED' | 'LOCKED';
    verificationStatus: 'VERIFIED' | 'UNVERIFIED';
    mustChangePassword: boolean;
}
