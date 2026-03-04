

import { Routes } from '@angular/router';
import { HorseCreateEditComponent, HorseCreateEditMode } from './component/horse/horse-create-edit/horse-create-edit.component';
import { HorseComponent } from './component/horse/horse.component';
import { OwnerList } from './component/owner/owner-list/owner-list';
import { OwnerCreate } from './component/owner/owner-create/owner-create';

import { HorseDetailComponent } from './component/horse/horse-detail/horse-detail';


export const routes: Routes = [
  // Horse-Routen
  { path: 'horses', children: [
      { path: '', component: HorseComponent }, // Liste
      { path: 'create', component: HorseCreateEditComponent, data: { mode: HorseCreateEditMode.create } },
      { path: ':id', component: HorseDetailComponent },
      { path: ':id/edit', component: HorseCreateEditComponent, data: { mode: HorseCreateEditMode.edit } }
    ]},
  // Owner-Routen
  { path: 'owners', children: [
      {path: '', component: OwnerList},
      {path: 'create', component: OwnerCreate}
    ]},
  // Wildcard-Route
  { path: '**', redirectTo: 'horses' },
];


