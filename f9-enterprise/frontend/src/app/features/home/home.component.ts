import { Component } from '@angular/core';
import { HeroComponent } from './components/hero/hero.component';
import { ServicesSectionComponent } from './components/services-section/services-section.component';
import { AboutComponent } from './components/about/about.component';
import { PortfolioComponent } from './components/portfolio/portfolio.component';
import { TestimonialsComponent } from './components/testimonials/testimonials.component';
import { ContactComponent } from './components/contact/contact.component';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
    HeroComponent,
    ServicesSectionComponent,
    AboutComponent,
    PortfolioComponent,
    TestimonialsComponent,
    ContactComponent
  ],
  template: `
    <app-hero />
    <app-services-section id="services" />
    <app-about id="about" />
    <app-portfolio id="portfolio" />
    <app-testimonials id="testimonials" />
    <app-contact id="contact" />
  `,
  styles: []
})
export class HomeComponent {}
