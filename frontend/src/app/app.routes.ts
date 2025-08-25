import { Routes } from '@angular/router';
import { ClientListComponent } from './components/client-list.component';
import { AccountListComponent } from './components/account-list.component';
import { MovementListComponent } from './components/movement-list.component';

export const routes: Routes = [
    { path: '', redirectTo: '/clients', pathMatch: 'full' },
    { path: 'clients', component: ClientListComponent },
    { path: 'clients/:clientId/accounts', component: AccountListComponent },
    { path: 'accounts/:accountNumber/movements', component: MovementListComponent }
];
