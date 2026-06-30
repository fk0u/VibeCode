package com.vibecode.app.ui.viewmodel;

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
public final class FileExplorerViewModel_Factory implements Factory<FileExplorerViewModel> {
  private final Provider<FileRepository> fileRepositoryProvider;

  public FileExplorerViewModel_Factory(Provider<FileRepository> fileRepositoryProvider) {
    this.fileRepositoryProvider = fileRepositoryProvider;
  }

  @Override
  public FileExplorerViewModel get() {
    return newInstance(fileRepositoryProvider.get());
  }

  public static FileExplorerViewModel_Factory create(
      Provider<FileRepository> fileRepositoryProvider) {
    return new FileExplorerViewModel_Factory(fileRepositoryProvider);
  }

  public static FileExplorerViewModel newInstance(FileRepository fileRepository) {
    return new FileExplorerViewModel(fileRepository);
  }
}
