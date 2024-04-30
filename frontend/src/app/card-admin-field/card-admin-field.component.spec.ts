import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CardAdminFieldComponent } from './card-admin-field.component';

describe('CardAdminFieldComponent', () => {
  let component: CardAdminFieldComponent;
  let fixture: ComponentFixture<CardAdminFieldComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CardAdminFieldComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(CardAdminFieldComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
