
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { HorseService } from 'src/app/service/horse.service';
import { HorseDetail, HorseParent } from '../../../dto/horse.dto';
import { Owner } from '../../../dto/owner.dto';
import { CommonModule } from '@angular/common';
import { ConfirmDeleteDialogComponent } from 'src/app/component/confirm-delete-dialog/confirm-delete-dialog.component';

const LOG = { info: console.log, warn: console.warn, error: console.error };

@Component({
  selector: 'app-horse-detail', // Selector remains the same
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    ConfirmDeleteDialogComponent
  ],
  templateUrl: './horse-detail.html',
  styleUrls: ['./horse-detail.scss']
})
export class HorseDetailComponent implements OnInit {
  horse: HorseDetail | null = null;
  horseId: number = 0;
  bannerError: string | null = null;
  horseToDelete: HorseDetail | null = null;

  constructor(
    private service: HorseService,
    private route: ActivatedRoute,
    private router: Router,
    private notification: ToastrService
  ) {}

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const idParam = params.get('id');
      if (idParam) {
        this.horseId = parseInt(idParam, 10);
        if (isNaN(this.horseId)) {
          this.handleError("Invalid horse ID in URL.");
        } else {
          this.loadHorseDetails();
        }
      } else {
        this.handleError("No horse ID found in URL.");
      }
    });
  }

  loadHorseDetails(): void {
    this.service.getById(this.horseId).subscribe({
      next: (data) => {
        this.horse = data;
        this.bannerError = null;
        LOG.info("Horse details loaded:", this.horse);
      },
      error: (error) => {
        console.error("Error loading horse details:", error);
        if (error.status === 404) {
          this.handleError(`Horse with ID ${this.horseId} not found.`);
        } else {
          this.handleError('Could not load horse details. Is the backend running?');
        }
        this.horse = null;
      }
    });
  }

  handleError(message: string): void {
    this.bannerError = message;
    this.notification.error(message, "Error");
  }

  ownerName(owner: Owner | undefined | null): string {
    return owner ? `${owner.firstName} ${owner.lastName}` : '—';
  }

  formatDate(date: Date | undefined): string {
    return date ? new Date(date).toLocaleDateString() : '—';
  }

  // --- Delete Logic ---
  startDeleteProcess(horse: HorseDetail) {
    this.horseToDelete = horse;
  }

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
          this.notification.error(`Horse "${nameToDelete}" could not be found. Maybe it was already deleted?`, 'Deletion Failed (404)');
          this.router.navigate(['/horses']);
        } else {
          const errorMessage = error.status === 0 ? 'Is the backend up?' : error.message;
          this.notification.error(errorMessage, 'Could Not Delete Horse');
        }
      }
    });
  }
}
