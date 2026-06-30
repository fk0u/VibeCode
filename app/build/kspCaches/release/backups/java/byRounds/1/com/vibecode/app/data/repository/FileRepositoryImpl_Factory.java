package com.vibecode.app.data.repository;

import android.content.Context;
import com.vibecode.app.data.preferences.AppPreferences;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class FileRepositoryImpl_Factory implements Factory<FileRepositoryImpl> {
  private final Provider<Context> contextProvider;

  private final Provider<AppPreferences> preferencesProvider;

  public FileRepositoryImpl_Factory(Provider<Context> contextProvider,
      Provider<AppPreferences> preferencesProvider) {
    this.contextProvider = contextProvider;
    this.preferencesProvider = preferencesProvider;
  }

  @Override
  public FileRepositoryImpl get() {
    return newInstance(contextProvider.get(), preferencesProvider.get());
  }

  public static FileRepositoryImpl_Factory create(Provider<Context> contextProvider,
      Provider<AppPreferences> preferencesProvider) {
    return new FileRepositoryImpl_Factory(contextProvider, preferencesProvider);
  }

  public static FileRepositoryImpl newInstance(Context context, AppPreferences preferences) {
    return new FileRepositoryImpl(context, preferences);
  }
}
