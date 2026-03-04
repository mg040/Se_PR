

import { Component, OnInit, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm, NgModel } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { Observable, of } from 'rxjs';
import { AutocompleteComponent } from 'src/app/component/autocomplete/autocomplete.component';


import { Horse, HorseCreate, convertFromHorseToCreate } from '../../../dto/horse';
import { HorseDetail, HorseParent, HorseUpdate } from '../../../dto/horse.dto';
import { Owner } from '../../../dto/owner.dto';
import { Sex } from '../../../dto/sex';

import { ErrorFormatterService } from 'src/app/service/error-formatter.service';
import { HorseService } from 'src/app/service/horse.service';
import { OwnerService } from 'src/app/service/owner.service';
import { formatIsoDate } from "../../../utils/date-helper";
import { ConfirmDeleteDialogComponent } from 'src/app/component/confirm-delete-dialog/confirm-delete-dialog.component';

const LOG = { info: console.log, warn: console.warn, error: console.error };

export enum HorseCreateEditMode { create, edit }

@Component({
  selector: 'app-horse-create-edit',
  templateUrl: './horse-create-edit.component.html',
  imports: [
    CommonModule,
    FormsModule,
    AutocompleteComponent,
    ConfirmDeleteDialogComponent
  ],
  standalone: true,
  styleUrls: ['./horse-create-edit.component.scss']
})
export class HorseCreateEditComponent implements OnInit {

  HorseCreateEditMode = HorseCreateEditMode;

  mode: HorseCreateEditMode = HorseCreateEditMode.create;
  horse: HorseDetail = {
    id: 0,
    name: '',
    description: '',
    dateOfBirth: new Date(),
    sex: Sex.female,
    owner: undefined,
    mother: undefined,
    father: undefined,
  };
  horseBirthDateIsSet = false;
  initialHorseDataLoaded = false;
  horseId: number | null = null;
  horseToDelete: HorseDetail | null = null;
  @ViewChild(ConfirmDeleteDialogComponent) confirmDeleteDialog!: ConfirmDeleteDialogComponent;

  constructor(
    private service: HorseService,
    private ownerService: OwnerService,
    private router: Router,
    private route: ActivatedRoute,
    private notification: ToastrService,
    private errorFormatter: ErrorFormatterService
  ) { }

  ngOnInit(): void {
    this.route.data.subscribe(data => {
      this.mode = data.mode;
      LOG.info(`Mode set to: ${HorseCreateEditMode[this.mode]}`);
      if (this.mode === HorseCreateEditMode.edit) {
        this.route.paramMap.subscribe(params => {
          const idParam = params.get('id');
          if (idParam) {
            this.horseId = parseInt(idParam, 10);
            if (!isNaN(this.horseId)) {
              this.loadHorseDataForEdit(this.horseId);
            } else {
              this.handleLoadError("Invalid horse ID in URL.");
            }
          } else {
            this.handleLoadError("No horse ID found in URL.");
          }
        });
      } else {
        this.horseBirthDateIsSet = false;

        this.initialHorseDataLoaded = true;
      }
    });
  }

  loadHorseDataForEdit(id: number): void {
    this.service.getById(id).subscribe({
      next: (data) => {
        LOG.info("Data received for editing:", data);
        this.horse = data; // Populate form model
        this.horseBirthDateIsSet = !!data.dateOfBirth;
        this.initialHorseDataLoaded = true;
      },
      error: (error) => {
        console.error("Error loading horse for edit:", error);
        this.handleLoadError(this.errorFormatter.format(error));
        this.initialHorseDataLoaded = true; // Complete loading even on error
      }
    });
  }

  handleLoadError(message: string): void {
    this.notification.error(message, "Error Loading Horse Data");

  }

  // getter für Templet
  public get heading(): string {
    switch (this.mode) {
      case HorseCreateEditMode.create: return 'Create New Horse';
      case HorseCreateEditMode.edit: return `Edit Horse: ${this.horse?.name ?? '...'}`;
      default: return '?';
    }
  }

  public get submitButtonText(): string {
    switch (this.mode) {
      case HorseCreateEditMode.create: return 'Create';
      case HorseCreateEditMode.edit: return 'Save Changes';
      default: return '?';
    }
  }

  private get modeActionFinished(): string {
    switch (this.mode) {
      case HorseCreateEditMode.create: return 'created';
      case HorseCreateEditMode.edit: return 'updated';
      default: return '?';
    }
  }

  // Datum handling
  public get horseBirthDateText(): string {
    if (this.horseBirthDateIsSet && this.horse.dateOfBirth && !isNaN(this.horse.dateOfBirth.getTime())) {
      return formatIsoDate(this.horse.dateOfBirth);
    }
    return '';
  }

  public set horseBirthDateText(date: string) {
    if (date) {
      const newDate = new Date(date);
      if (!isNaN(newDate.getTime())) {
        this.horse.dateOfBirth = newDate;
        this.horseBirthDateIsSet = true;
      } else {
        this.horseBirthDateIsSet = false;
      }
    } else {
      this.horseBirthDateIsSet = false;
    }
  }

  // Autocomplete  Formatting
  ownerSuggestions = (input: string): Observable<Owner[]> => (input === '')
    ? of([])
    : this.ownerService.searchByName(input, 5);

  parentSuggestions = (input: string): Observable<HorseParent[]> => (input === '')
    ? of([])
    : this.service.searchHorsesByName(input, 5); // Uses placeholder in HorseService

  public formatOwnerName(owner: Owner | null | undefined): string {
    return (owner?.firstName || owner?.lastName)
      ? `${owner.firstName ?? ''} ${owner.lastName ?? ''}`.trim()
      : '';
  }

  public formatParentName(parent: HorseParent | null | undefined): string {
    return parent ? `${parent.name} (${parent.dateOfBirth ? new Date(parent.dateOfBirth).getFullYear() : 'Year unknown'})` : '';
  }

  // form submissions
  public onSubmit(form: NgForm): void {
    LOG.info('Form submitted. Valid?', form.valid, 'Mode:', HorseCreateEditMode[this.mode], 'Data:', this.horse);
    if (form.valid) {

      let observable: Observable<HorseDetail | Horse>;

      switch (this.mode) {
        case HorseCreateEditMode.create:
          // Use convertFromHorseToCreate if it correctly maps HorseDetail fields to HorseCreate
          // Assuming convertFromHorseToCreate can handle HorseDetail input or needs adjustment
          // Let's manually create the DTO to be sure it matches HorseCreate from horse.ts
          const createDto: HorseCreate = {
            name: this.horse.name,
            description: this.horse.description?.trim() || undefined, // Use undefined if empty
            dateOfBirth: this.horse.dateOfBirth,
            sex: this.horse.sex,
            ownerId: this.horse.owner?.id,

          };
          observable = this.service.create(createDto);
          break;

        case HorseCreateEditMode.edit:
          if (this.horseId === null) {
            this.notification.error('Cannot update horse without an ID.', 'Update Error');
            return;
          }
          // Create HorseUpdate DTO from horse.dto.ts
          const updateDto: HorseUpdate = {
            id: this.horseId,
            name: this.horse.name,
            description: this.horse.description?.trim() || undefined,
            dateOfBirth: this.horse.dateOfBirth,
            sex: this.horse.sex,
            ownerId: this.horse.owner?.id,
            motherId: this.horse.mother?.id,
            fatherId: this.horse.father?.id,
          };
          observable = this.service.update(updateDto);
          break;

        default:
          this.notification.error('An unexpected error occurred (Unknown mode).', 'Error');
          return;
      }

      observable.subscribe({
        next: (data: Horse | HorseDetail) => {
          this.notification.success(`Horse "${data.name}" successfully ${this.modeActionFinished}.`);
          this.router.navigate(['/horses']); // Navigate back to list
        },
        error: error => {
          console.error(`Error ${this.modeActionFinished} horse`, error);
          this.notification.error(this.errorFormatter.format(error), `Could Not ${this.submitButtonText} Horse`, {
            enableHtml: true,
            timeOut: 10000,
          });
        }
      });
    } else {
      LOG.warn('Submit attempted on invalid form.');
      this.notification.error('Please check the form for errors.', 'Invalid Form');
      Object.values(form.controls).forEach(control => control.markAsTouched());
    }
  }



  //da nocheinmal schauen


//  Delete Logic
  startDeleteProcess() {
    if (this.mode === HorseCreateEditMode.edit && this.horse) {
      this.horseToDelete = this.horse;

    } else {
      LOG.warn("Delete process started in create mode or without horse data.");
    }
  }

  // Implementierung eingefügt
  onDeleteConfirmed() {
    if (!this.horseToDelete || this.horseToDelete.id === undefined) {
      LOG.error("Horse to delete is not set or has no ID");
      return;
    }
    const idToDelete = this.horseToDelete.id;
    const nameToDelete = this.horseToDelete.name;
    LOG.info(`Attempting to delete horse with ID: ${idToDelete}`);
    this.service.delete(idToDelete).subscribe({
      next: () => {
        LOG.info(`Successfully deleted horse ID: ${idToDelete}`);
        this.notification.success(`Horse "${nameToDelete}" successfully deleted.`);
        this.router.navigate(['/horses']);
      },
      error: error => {
        LOG.warn(`Failed to delete horse ID: ${idToDelete}. Error: ${error.message}`, error);
        this.horseToDelete = null;
        if (error.status === 404) {
          this.notification.error(`Horse "${nameToDelete}" could not be found.`, 'Deletion Failed (404)');
          this.router.navigate(['/horses']);
        } else {
          const errorMessage = error.status === 0 ? 'Is the backend up?' : error.message;
          this.notification.error(errorMessage, 'Could Not Delete Horse');
        }
      }
    });
  }

  // CSS Classes

  public dynamicCssClassesForInput(input: NgModel | null): any {
    if (!input) { return {}; }
    // Zeige 'is-invalid', if invalid or touched and not exchanged formular
    const formSubmitted = (input.formDirective as NgForm)?.submitted;
    const isInvalid = !input.valid && (input.touched || input.dirty || formSubmitted);
    return { 'is-invalid': isInvalid };
  }

}
