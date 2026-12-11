import { bootstrapApplication } from '@angular/platform-browser';
import { registerLocaleData } from '@angular/common';
import localeFrTN from '@angular/common/locales/fr-TN';
import { appConfig } from './app/app.config';
import { App } from './app/app';

registerLocaleData(localeFrTN, 'fr-TN');

bootstrapApplication(App, appConfig).catch((err) => console.error(err));
