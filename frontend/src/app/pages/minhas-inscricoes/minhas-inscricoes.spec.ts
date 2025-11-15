import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MinhasInscricoes } from './minhas-inscricoes';

describe('MinhasInscricoes', () => {
  let component: MinhasInscricoes;
  let fixture: ComponentFixture<MinhasInscricoes>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MinhasInscricoes]
    })
    .compileComponents();

    fixture = TestBed.createComponent(MinhasInscricoes);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
