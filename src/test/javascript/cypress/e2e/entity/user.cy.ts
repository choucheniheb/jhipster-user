import {
  entityConfirmDeleteButtonSelector,
  entityCreateButtonSelector,
  entityCreateCancelButtonSelector,
  entityCreateSaveButtonSelector,
  entityDeleteButtonSelector,
  entityDetailsBackButtonSelector,
  entityDetailsButtonSelector,
  entityEditButtonSelector,
  entityTableSelector,
} from '../../support/entity';

describe('User e2e test', () => {
  const userPageUrl = '/userservice/user';
  const userPageUrlPattern = new RegExp('/userservice/user(\\?.*)?$');
  const username = Cypress.env('E2E_USERNAME') ?? 'user';
  const password = Cypress.env('E2E_PASSWORD') ?? 'user';
  const userSample = {
    firstName: 'Antwan',
    lastName: 'Green',
    phoneNumber: 'barring famously while',
    password: 'eW5XXXXX',
    isActive: true,
  };

  let user;

  beforeEach(() => {
    cy.login(username, password);
  });

  beforeEach(() => {
    cy.intercept('GET', '/services/userservice/api/users+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/services/userservice/api/users').as('postEntityRequest');
    cy.intercept('DELETE', '/services/userservice/api/users/*').as('deleteEntityRequest');
  });

  afterEach(() => {
    if (user) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/services/userservice/api/users/${user.id}`,
      }).then(() => {
        user = undefined;
      });
    }
  });

  it('Users menu should load Users page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('userservice/user');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('User').should('exist');
    cy.url().should('match', userPageUrlPattern);
  });

  describe('User page', () => {
    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(userPageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create User page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.url().should('match', new RegExp('/userservice/user/new$'));
        cy.getEntityCreateUpdateHeading('User');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', userPageUrlPattern);
      });
    });

    describe('with existing value', () => {
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/services/userservice/api/users',
          body: userSample,
        }).then(({ body }) => {
          user = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/services/userservice/api/users+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              headers: {
                link: '<http://localhost/services/userservice/api/users?page=0&size=20>; rel="last",<http://localhost/services/userservice/api/users?page=0&size=20>; rel="first"',
              },
              body: [user],
            },
          ).as('entitiesRequestInternal');
        });

        cy.visit(userPageUrl);

        cy.wait('@entitiesRequestInternal');
      });

      it('detail button click should load details User page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('user');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', userPageUrlPattern);
      });

      it('edit button click should load edit User page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('User');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', userPageUrlPattern);
      });

      it('edit button click should load edit User page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('User');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', userPageUrlPattern);
      });

      it('last delete button click should delete instance of User', () => {
        cy.intercept('GET', '/services/userservice/api/users/*').as('dialogDeleteRequest');
        cy.get(entityDeleteButtonSelector).last().click();
        cy.wait('@dialogDeleteRequest');
        cy.getEntityDeleteDialogHeading('user').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', userPageUrlPattern);

        user = undefined;
      });
    });
  });

  describe('new User page', () => {
    beforeEach(() => {
      cy.visit(`${userPageUrl}`);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('User');
    });

    it('should create an instance of User', () => {
      cy.get(`[data-cy="firstName"]`).type('Gwendolyn');
      cy.get(`[data-cy="firstName"]`).should('have.value', 'Gwendolyn');

      cy.get(`[data-cy="lastName"]`).type('MacGyver');
      cy.get(`[data-cy="lastName"]`).should('have.value', 'MacGyver');

      cy.get(`[data-cy="profileImageUrl"]`).type('inspect crowded phooey');
      cy.get(`[data-cy="profileImageUrl"]`).should('have.value', 'inspect crowded phooey');

      cy.get(`[data-cy="mail"]`).type('for mid');
      cy.get(`[data-cy="mail"]`).should('have.value', 'for mid');

      cy.get(`[data-cy="phoneNumber"]`).type('as imaginative');
      cy.get(`[data-cy="phoneNumber"]`).should('have.value', 'as imaginative');

      cy.get(`[data-cy="password"]`).type('UT6jnXXX');
      cy.get(`[data-cy="password"]`).should('have.value', 'UT6jnXXX');

      cy.get(`[data-cy="oldPassword"]`).type('arcade round');
      cy.get(`[data-cy="oldPassword"]`).should('have.value', 'arcade round');

      cy.get(`[data-cy="lastLoginAt"]`).type('2025-09-06');
      cy.get(`[data-cy="lastLoginAt"]`).blur();
      cy.get(`[data-cy="lastLoginAt"]`).should('have.value', '2025-09-06');

      cy.get(`[data-cy="isActive"]`).should('not.be.checked');
      cy.get(`[data-cy="isActive"]`).click();
      cy.get(`[data-cy="isActive"]`).should('be.checked');

      cy.get(`[data-cy="isVerified"]`).should('not.be.checked');
      cy.get(`[data-cy="isVerified"]`).click();
      cy.get(`[data-cy="isVerified"]`).should('be.checked');

      cy.get(`[data-cy="verificationToken"]`).type('distorted');
      cy.get(`[data-cy="verificationToken"]`).should('have.value', 'distorted');

      cy.get(`[data-cy="resetToken"]`).type('happy-go-lucky ugh hold');
      cy.get(`[data-cy="resetToken"]`).should('have.value', 'happy-go-lucky ugh hold');

      cy.get(`[data-cy="resetTokenExpiry"]`).type('2025-09-06');
      cy.get(`[data-cy="resetTokenExpiry"]`).blur();
      cy.get(`[data-cy="resetTokenExpiry"]`).should('have.value', '2025-09-06');

      cy.get(`[data-cy="twoFactorCode"]`).type('preheat');
      cy.get(`[data-cy="twoFactorCode"]`).should('have.value', 'preheat');

      cy.get(`[data-cy="twoFactorExpiry"]`).type('2025-09-06');
      cy.get(`[data-cy="twoFactorExpiry"]`).blur();
      cy.get(`[data-cy="twoFactorExpiry"]`).should('have.value', '2025-09-06');

      cy.get(`[data-cy="createdAt"]`).type('2025-09-06');
      cy.get(`[data-cy="createdAt"]`).blur();
      cy.get(`[data-cy="createdAt"]`).should('have.value', '2025-09-06');

      cy.get(`[data-cy="updatedAt"]`).type('2025-09-06');
      cy.get(`[data-cy="updatedAt"]`).blur();
      cy.get(`[data-cy="updatedAt"]`).should('have.value', '2025-09-06');

      cy.get(`[data-cy="deletedAt"]`).type('2025-09-06');
      cy.get(`[data-cy="deletedAt"]`).blur();
      cy.get(`[data-cy="deletedAt"]`).should('have.value', '2025-09-06');

      cy.get(entityCreateSaveButtonSelector).click();

      cy.wait('@postEntityRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(201);
        user = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.url().should('match', userPageUrlPattern);
    });
  });
});
