package com.example.ecommecer_project.base;

import java.lang.ref.WeakReference;

/**
 * Base implementation of Presenter
 * @param <V> View type
 */
public abstract class BasePresenterImpl<V extends BaseView> implements BasePresenter<V> {
    private WeakReference<V> viewRef;

    @Override
    public void attachView(V view) {
        viewRef = new WeakReference<>(view);
    }

    @Override
    public void detachView() {
        if (viewRef != null) {
            viewRef.clear();
            viewRef = null;
        }
    }

    @Override
    public boolean isViewAttached() {
        return viewRef != null && viewRef.get() != null;
    }

    @Override
    public V getView() {
        return viewRef == null ? null : viewRef.get();
    }

    /**
     * Check if view is attached and execute action
     * @param action Action to execute if view is attached
     */
    protected void ifViewAttached(ViewAction<V> action) {
        if (isViewAttached()) {
            action.run(getView());
        }
    }

    public interface ViewAction<V> {
        void run(V view);
    }
}
