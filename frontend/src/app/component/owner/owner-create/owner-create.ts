import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { OwnerService } from 'src/app/service/owner.service';
import { OwnerCreateDto } from 'src/app/dto/owner.dto';

@Component({
  selector: 'app-owner-create',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './owner-create.html',
  styleUrls: ['./owner-create.scss']
})
export class OwnerCreate {

  owner: OwnerCreateDto = {
    firstName: '',
    lastName: '',
    email: ''
  };

  constructor(
    private service: OwnerService,
    private router: Router,
    private notification: ToastrService
  ) {}

  public onSubmit(form: NgForm): void {
    if (form.invalid) {
      this.notification.error('Please fill in all required fields.', 'Validation Error');
      return;
    }

    this.service.create(this.owner).subscribe({
      next: (createdOwner) => {
        this.notification.success(`Owner ${createdOwner.firstName} ${createdOwner.lastName} successfully created.`);
        this.router.navigate(['/owners']);
      },
      error: (error) => {
        console.error('Error creating owner:', error);
        if (error.status === 422) {

          this.notification.error(error.error.errors.join('<br>'), 'Validation Failed (422)', { enableHtml: true });
        } else {
          this.notification.error('Could not create owner. Is the backend running?', 'Error');
        }
      }
    });
  }
}
