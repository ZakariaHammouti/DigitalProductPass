export type RegisterUser = {
    username: string;
    password: string;
    email: string;
    company: string;
    role: 'MANUFACTURER' | 'RECYCLER';
    vatId: string;
    commercialRegisterNumber: string;
    registerCourt: string;
    earNumber?: string;
}
