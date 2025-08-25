export interface Client {
    id?: number;
    name: string;
    gender: string;
    age: number;
    identification: string;
    address: string;
    phone: string;
    password: string;
    status: boolean;
}

export interface Account {
    accountNumber: string;
    accountType: string;
    initialBalance: number;
    currentBalance?: number;
    status: boolean;
    clientId: number;
}

export interface Movement {
    id?: number;
    date: Date;
    type: string;
    amount: number;
    balance: number;
    accountNumber: string;
}
