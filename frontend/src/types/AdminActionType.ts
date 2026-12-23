export type AdminActionType = 'REJECT' | 'LOCK_USER' | 'UNLOCK_USER' | 'CREATE_AUTHORITY' | 'CREATE_ACTIVATION_CODE';

export type AdminAction = {
    id: string;
    type: AdminActionType;
    createdAt: string;
    targetUserId: string;
    targetUsername: string;
    targetCompany: string | null;
}
