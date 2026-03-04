

import { Owner } from './owner.dto';
import { Sex } from './sex';

export interface HorseDetail {
  id: number;
  name: string;
  description?: string;
  dateOfBirth: Date;
  sex: Sex;
  owner?: Owner;
  mother?: HorseParent;
  father?: HorseParent;
}

export interface HorseParent {
  id: number;
  name: string;
  dateOfBirth: Date;
}


export interface HorseUpdate {
  id: number;
  name: string;
  description?: string;
  dateOfBirth: Date;
  sex: Sex;
  ownerId?: number;
  motherId?: number;
  fatherId?: number;
}


