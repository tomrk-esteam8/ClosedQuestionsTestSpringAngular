import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { StudentSessionService } from '../../services/student-session.service';

@Component({
  selector: 'app-result',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './result.component.html',
  styleUrls: ['./result.component.css']
})
export class ResultComponent {
  constructor(
    public session: StudentSessionService,
    private router: Router
  ) {}

  restart(): void {
    this.session.clear();
    this.router.navigate(['/']);
  }
}
