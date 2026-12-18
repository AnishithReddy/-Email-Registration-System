import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { PasswordCreation } from './password-creation';

describe('PasswordCreation', () => {
  let component: PasswordCreation;
  let fixture: ComponentFixture<PasswordCreation>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PasswordCreation],
      providers: [
        provideHttpClient(),
        provideRouter([])
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(PasswordCreation);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
