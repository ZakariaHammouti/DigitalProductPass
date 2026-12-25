export type RegisterUser = {
    username: string;
    password: string;
    email: string;
    company: string;
    role: 'MANUFACTURER' | 'RECYCLER' | 'SECOND_LIFE';
    vatId: string;
    commercialRegisterNumber: string;
    registerCourt: string;
    earNumber?: string;
}
