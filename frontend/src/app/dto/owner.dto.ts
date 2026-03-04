export interface Owner {
  id: number;
  firstName: string;
  lastName: string;
  email?: string;
}


export interface OwnerCreateDto {
  firstName: string;
  lastName: string;
  email?: string;
}


export enum Sex {
  female = 'FEMALE',
  male = 'MALE',
}
