import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.isLoggedIn && auth.isAdmin) {
    return true;
  }
  if (auth.isLoggedIn) {
    void router.navigate(['/profile']);
    return false;
  }
  void router.navigate(['/login']);
  return false;
};
