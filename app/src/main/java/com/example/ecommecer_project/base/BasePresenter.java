package com.example.ecommecer_project.base;

/**
 * Base interface for all Presenters in MVP architecture
 * @param <V> View type
 */
public interface BasePresenter<V extends BaseView> {
    /**
     * Attach view to presenter
     * @param view View instance
     */
    void attachView(V view);

    /**
     * Detach view from presenter
     */
    void detachView();

    /**
     * Check if view is attached
     * @return true if view is attached
     */
    boolean isViewAttached();

    /**
     * Get attached view
     * @return View instance
     */
    V getView();
}
