import React from 'react';
import { useApp } from '../context/AppContext';

export function PermissionsScreen() {
  const { permissions, grantPermission, goBack, navigate } = useApp();

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col justify-between pb-8">
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center gap-3">
        <button
          type="button"
          onClick={() => goBack('settings')}
          aria-label="Back to Settings"
          className="inline-flex items-center justify-center w-11 h-11 rounded-full hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container cursor-pointer"
        >
          <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
            arrow_back
          </span>
        </button>
        <h1 className="font-title text-title-lg text-light-on-surface dark:text-dark-on-surface">
          App Permissions
        </h1>
      </header>

      <main className="flex flex-col gap-3 px-page-margin pt-4 mb-auto">
        <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
          Permissions are requested only for the automation features you choose to enable.
        </p>

        {permissions.map((perm) => (
          <article
            key={perm.id}
            className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex items-center justify-between gap-3"
          >
            <div className="flex flex-col gap-0.5">
              <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                {perm.title}
              </h2>
              <p className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                {perm.description}
              </p>
            </div>
            {perm.granted ? (
              <span className="px-2.5 py-1 rounded-DEFAULT bg-success-container text-on-success-container font-label text-label-sm shrink-0">
                Granted
              </span>
            ) : (
              <button
                type="button"
                onClick={() => grantPermission(perm.id)}
                className="min-h-[40px] px-3 py-1.5 rounded-md bg-light-primary-container text-light-on-primary-container hover:bg-light-primary font-label text-label-sm shrink-0 cursor-pointer"
              >
                Grant
              </button>
            )}
          </article>
        ))}
      </main>

      <footer className="px-page-margin pt-4">
        <button
          type="button"
          onClick={() => navigate('dashboard')}
          className="w-full min-h-[48px] px-6 py-3 rounded-md bg-light-primary-container text-light-on-primary-container hover:bg-light-primary font-label text-label-lg flex items-center justify-center shadow-sm cursor-pointer"
        >
          Continue to Dashboard
        </button>
      </footer>
    </div>
  );
}
