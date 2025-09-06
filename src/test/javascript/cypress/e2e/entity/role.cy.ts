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

describe('Role e2e test', () => {
  const rolePageUrl = '/userservice/role';
  const rolePageUrlPattern = new RegExp('/userservice/role(\\?.*)?$');
  const username = Cypress.env('E2E_USERNAME') ?? 'user';
  const password = Cypress.env('E2E_PASSWORD') ?? 'user';
  const roleSample = { name: 'meh slimy' };

  let role;

  beforeEach(() => {
    cy.login(username, password);
  });

  beforeEach(() => {
    cy.intercept('GET', '/services/userservice/api/roles+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/services/userservice/api/roles').as('postEntityRequest');
    cy.intercept('DELETE', '/services/userservice/api/roles/*').as('deleteEntityRequest');
  });

  afterEach(() => {
    if (role) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/services/userservice/api/roles/${role.id}`,
      }).then(() => {
        role = undefined;
      });
    }
  });

  it('Roles menu should load Roles page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('userservice/role');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('Role').should('exist');
    cy.url().should('match', rolePageUrlPattern);
  });

  describe('Role page', () => {
    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(rolePageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create Role page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.url().should('match', new RegExp('/userservice/role/new$'));
        cy.getEntityCreateUpdateHeading('Role');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', rolePageUrlPattern);
      });
    });

    describe('with existing value', () => {
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/services/userservice/api/roles',
          body: roleSample,
        }).then(({ body }) => {
          role = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/services/userservice/api/roles+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              headers: {
                link: '<http://localhost/services/userservice/api/roles?page=0&size=20>; rel="last",<http://localhost/services/userservice/api/roles?page=0&size=20>; rel="first"',
              },
              body: [role],
            },
          ).as('entitiesRequestInternal');
        });

        cy.visit(rolePageUrl);

        cy.wait('@entitiesRequestInternal');
      });

      it('detail button click should load details Role page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('role');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', rolePageUrlPattern);
      });

      it('edit button click should load edit Role page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Role');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', rolePageUrlPattern);
      });

      it('edit button click should load edit Role page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Role');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', rolePageUrlPattern);
      });

      it('last delete button click should delete instance of Role', () => {
        cy.intercept('GET', '/services/userservice/api/roles/*').as('dialogDeleteRequest');
        cy.get(entityDeleteButtonSelector).last().click();
        cy.wait('@dialogDeleteRequest');
        cy.getEntityDeleteDialogHeading('role').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', rolePageUrlPattern);

        role = undefined;
      });
    });
  });

  describe('new Role page', () => {
    beforeEach(() => {
      cy.visit(`${rolePageUrl}`);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('Role');
    });

    it('should create an instance of Role', () => {
      cy.get(`[data-cy="name"]`).type('during joyously');
      cy.get(`[data-cy="name"]`).should('have.value', 'during joyously');

      cy.get(`[data-cy="description"]`).type('slowly');
      cy.get(`[data-cy="description"]`).should('have.value', 'slowly');

      cy.get(`[data-cy="isDefault"]`).should('not.be.checked');
      cy.get(`[data-cy="isDefault"]`).click();
      cy.get(`[data-cy="isDefault"]`).should('be.checked');

      cy.get(`[data-cy="level"]`).type('4358');
      cy.get(`[data-cy="level"]`).should('have.value', '4358');

      cy.get(`[data-cy="createdAt"]`).type('2025-09-06');
      cy.get(`[data-cy="createdAt"]`).blur();
      cy.get(`[data-cy="createdAt"]`).should('have.value', '2025-09-06');

      cy.get(`[data-cy="updatedAt"]`).type('2025-09-06');
      cy.get(`[data-cy="updatedAt"]`).blur();
      cy.get(`[data-cy="updatedAt"]`).should('have.value', '2025-09-06');

      cy.get(`[data-cy="deletedAt"]`).type('2025-09-05');
      cy.get(`[data-cy="deletedAt"]`).blur();
      cy.get(`[data-cy="deletedAt"]`).should('have.value', '2025-09-05');

      cy.get(entityCreateSaveButtonSelector).click();

      cy.wait('@postEntityRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(201);
        role = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.url().should('match', rolePageUrlPattern);
    });
  });
});
