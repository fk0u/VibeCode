package com.vibecode.app.ui.viewmodel;

import com.vibecode.app.data.preferences.AppPreferences;
import com.vibecode.app.domain.repository.FileRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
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
public final class EditorViewModel_Factory implements Factory<EditorViewModel> {
  private final Provider<FileRepository> fileRepositoryProvider;

  private final Provider<AppPreferences> preferencesProvider;

  public EditorViewModel_Factory(Provider<FileRepository> fileRepositoryProvider,
      Provider<AppPreferences> preferencesProvider) {
    this.fileRepositoryProvider = fileRepositoryProvider;
    this.preferencesProvider = preferencesProvider;
  }

  @Override
  public EditorViewModel get() {
    return newInstance(fileRepositoryProvider.get(), preferencesProvider.get());
  }

  public static EditorViewModel_Factory create(Provider<FileRepository> fileRepositoryProvider,
      Provider<AppPreferences> preferencesProvider) {
    return new EditorViewModel_Factory(fileRepositoryProvider, preferencesProvider);
  }

  public static EditorViewModel newInstance(FileRepository fileRepository,
      AppPreferences preferences) {
    return new EditorViewModel(fileRepository, preferences);
  }
}
