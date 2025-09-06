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

describe('Module e2e test', () => {
  const modulePageUrl = '/userservice/module';
  const modulePageUrlPattern = new RegExp('/userservice/module(\\?.*)?$');
  const username = Cypress.env('E2E_USERNAME') ?? 'user';
  const password = Cypress.env('E2E_PASSWORD') ?? 'user';
  const moduleSample = { name: 'quickly' };

  let module;

  beforeEach(() => {
    cy.login(username, password);
  });

  beforeEach(() => {
    cy.intercept('GET', '/services/userservice/api/modules+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/services/userservice/api/modules').as('postEntityRequest');
    cy.intercept('DELETE', '/services/userservice/api/modules/*').as('deleteEntityRequest');
  });

  afterEach(() => {
    if (module) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/services/userservice/api/modules/${module.id}`,
      }).then(() => {
        module = undefined;
      });
    }
  });

  it('Modules menu should load Modules page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('userservice/module');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('Module').should('exist');
    cy.url().should('match', modulePageUrlPattern);
  });

  describe('Module page', () => {
    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(modulePageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create Module page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.url().should('match', new RegExp('/userservice/module/new$'));
        cy.getEntityCreateUpdateHeading('Module');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', modulePageUrlPattern);
      });
    });

    describe('with existing value', () => {
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/services/userservice/api/modules',
          body: moduleSample,
        }).then(({ body }) => {
          module = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/services/userservice/api/modules+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              headers: {
                link: '<http://localhost/services/userservice/api/modules?page=0&size=20>; rel="last",<http://localhost/services/userservice/api/modules?page=0&size=20>; rel="first"',
              },
              body: [module],
            },
          ).as('entitiesRequestInternal');
        });

        cy.visit(modulePageUrl);

        cy.wait('@entitiesRequestInternal');
      });

      it('detail button click should load details Module page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('module');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', modulePageUrlPattern);
      });

      it('edit button click should load edit Module page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Module');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', modulePageUrlPattern);
      });

      it('edit button click should load edit Module page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('Module');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', modulePageUrlPattern);
      });

      it('last delete button click should delete instance of Module', () => {
        cy.intercept('GET', '/services/userservice/api/modules/*').as('dialogDeleteRequest');
        cy.get(entityDeleteButtonSelector).last().click();
        cy.wait('@dialogDeleteRequest');
        cy.getEntityDeleteDialogHeading('module').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.url().should('match', modulePageUrlPattern);

        module = undefined;
      });
    });
  });

  describe('new Module page', () => {
    beforeEach(() => {
      cy.visit(`${modulePageUrl}`);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('Module');
    });

    it('should create an instance of Module', () => {
      cy.get(`[data-cy="name"]`).type('towards phooey');
      cy.get(`[data-cy="name"]`).should('have.value', 'towards phooey');

      cy.get(`[data-cy="description"]`).type('scale into oddly');
      cy.get(`[data-cy="description"]`).should('have.value', 'scale into oddly');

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
        module = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.url().should('match', modulePageUrlPattern);
    });
  });
});
