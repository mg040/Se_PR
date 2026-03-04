import {Component, OnInit} from '@angular/core';
import {RouterLink} from '@angular/router';
import {ToastrService} from 'ngx-toastr';
import {OwnerService} from 'src/app/service/owner.service';
import {Owner} from 'src/app/dto/owner.dto';
import {CommonModule} from '@angular/common';

@Component({
  selector: 'app-owner-list',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink
  ],
  templateUrl: './owner-list.html',
  styleUrls: ['./owner-list.scss']
})
export class OwnerList implements OnInit {
  owners: Owner[] = [];
  bannerError: string | null = null;

  constructor(
    private service: OwnerService,
    private notification: ToastrService,
  ) {
  }

  ngOnInit(): void {
    this.reloadOwners();
  }

  reloadOwners() {
    this.service.getAll()
      .subscribe({
        next: data => {
          this.owners = data;
          this.bannerError = null;
        },
        error: error => {
          console.error('Error fetching owners', error);
          this.bannerError = 'Could not fetch owners: ' + error.message;
          const errorMessage = error.status === 0
            ? 'Is the backend up?'
            : error.message.message;
          this.notification.error(errorMessage, 'Could Not Fetch Owners');
        }
      });
  }
}
