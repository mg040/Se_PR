import { Component, OnInit, ViewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { AutocompleteComponent } from 'src/app/component/autocomplete/autocomplete.component';
import { HorseService } from 'src/app/service/horse.service';
import { Horse } from 'src/app/dto/horse';
import { Owner } from 'src/app/dto/owner.dto';
import { ConfirmDeleteDialogComponent } from 'src/app/component/confirm-delete-dialog/confirm-delete-dialog.component';
import { CommonModule } from '@angular/common';

//konsole logger
const LOG = {
  info: console.log,
  warn: console.warn,
  error: console.error,
  trace: console.log,
  debug: console.log,
};

@Component({
  selector: 'app-horse',
  templateUrl: './horse.component.html',
  imports: [
    CommonModule,
    RouterLink,
    FormsModule,
    AutocompleteComponent,
    ConfirmDeleteDialogComponent
  ],
  standalone: true,
  styleUrls: ['./horse.component.scss']
})
export class HorseComponent implements OnInit {
  horses: Horse[] = [];
  bannerError: string | null = null;
  horseToDelete: Horse | null = null;
  @ViewChild(ConfirmDeleteDialogComponent) confirmDeleteDialog!: ConfirmDeleteDialogComponent;

  constructor(
    private service: HorseService,
    private notification: ToastrService,
  ) { }

  ngOnInit(): void {
    this.reloadHorses();
  }

  reloadHorses() {
    this.service.getAll()
      .subscribe({
        next: data => {
          this.horses = data;
          this.bannerError = null;
        },
        error: error => {
          console.error('Error fetching horses', error);
          this.bannerError = 'Could not fetch horses: ' + error.message;
          const errorMessage = error.status === 0
            ? 'Is the backend up?'
            : error.message;
          this.notification.error(errorMessage, 'Could Not Fetch Horses');
        }
      });
  }

  ownerName(owner: Owner | undefined | null): string {
    return owner
      ? `${owner.firstName} ${owner.lastName}`
      : '';
  }


  dateOfBirthAsLocaleDate(horse: Horse): string {

    if (horse.dateOfBirth instanceof Date) {
      return horse.dateOfBirth.toLocaleDateString();
    } else if (horse.dateOfBirth) {

      try {
        return new Date(horse.dateOfBirth).toLocaleDateString();
      } catch (e) {
        console.error("Error formatting date:", horse.dateOfBirth, e);
        return 'Invalid Date';
      }
    }
    return '';
  }



  startDeleteProcess(horse: Horse) {
    this.horseToDelete = horse;

  }


  onDeleteConfirmed() {
    if (!this.horseToDelete || this.horseToDelete.id === undefined) {
      LOG.error("Horse to delete is not set or has no ID");
      return;
    }

    const horseIdToDelete = this.horseToDelete.id;
    const horseNameToDelete = this.horseToDelete.name;

    LOG.info(`Attempting to delete horse with ID: ${horseIdToDelete}`);

    this.service.delete(horseIdToDelete).subscribe({
      next: () => {
        LOG.info(`Successfully deleted horse ID: ${horseIdToDelete}`);
        this.notification.success(`Horse "${horseNameToDelete}" successfully deleted.`);
        this.horseToDelete = null;
        this.reloadHorses();
      },
      error: error => {
        LOG.warn(`Failed to delete horse ID: ${horseIdToDelete}. Error: ${error.message}`, error);
        console.error('Error deleting horse', error);
        this.horseToDelete = null;

        if (error.status === 404) {
          this.notification.error(`Horse "${horseNameToDelete}" could not be found. Maybe it was already deleted?`, 'Deletion Failed (404)');
        } else {

          const errorMessage = error.status === 0
            ? 'Is the backend up?'
            : error.message;
          this.notification.error(errorMessage, 'Could Not Delete Horse');
        }

      }
    });
  }
}
