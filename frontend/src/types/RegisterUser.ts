export type RegisterUser = {
    username: string;
    password: string;
    email: string;
    company: string;
    role: 'MANUFACTURER' | 'RECYCLER'
}