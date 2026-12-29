import { Service } from '@angular/core';
import Keycloak from 'keycloak-js';

const SECONDS_LEFT = 30;

/** The login. The password and the PKCE steps stay between Keycloak and its adapter. */
@Service()
export class Auth {
  private readonly keycloak = new Keycloak({
    url: 'http://localhost:8180',
    realm: 'mentorly-bank',
    clientId: 'bank-web',
  });

  /** Sends the browser to Keycloak, unless it comes back from there with a code. */
  signIn(): Promise<boolean> {
    return this.keycloak.init({
      onLoad: 'login-required',
      flow: 'standard',
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
  }

  /** The access token, renewed when it is about to expire. It lives in memory, never in localStorage. */
  async token(): Promise<string> {
    try {
      await this.keycloak.updateToken(SECONDS_LEFT);
    } catch {
      await this.keycloak.login();
    }
    return this.keycloak.token ?? '';
  }

  signOut(): Promise<void> {
    return this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
