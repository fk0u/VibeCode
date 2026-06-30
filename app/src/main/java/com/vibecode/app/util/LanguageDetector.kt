package com.vibecode.app.util

/**
 * Detects the Monaco Editor language identifier from a file extension.
 * Maps 100+ file extensions to their corresponding Monaco language IDs.
 */
object LanguageDetector {

    /**
     * Get the Monaco language identifier for a given file extension.
     *
     * @param extension File extension (without dot), case-insensitive
     * @return Monaco language ID (e.g., "kotlin", "javascript")
     */
    fun detectLanguage(extension: String): String {
        return extensionToLanguageMap[extension.lowercase()] ?: "plaintext"
    }

    /**
     * Get the Monaco language identifier for a given file name.
     *
     * @param fileName Full file name
     * @return Monaco language ID
     */
    fun detectLanguageFromFileName(fileName: String): String {
        // Check for special file names first
        specialFileNames[fileName.lowercase()]?.let { return it }

        // Fall back to extension-based detection
        val extension = fileName.substringAfterLast('.', "")
        return if (extension.isNotEmpty()) detectLanguage(extension) else "plaintext"
    }

    /**
     * Get display name for a language ID.
     */
    fun getLanguageDisplayName(languageId: String): String {
        return languageDisplayNames[languageId] ?: languageId.replaceFirstChar { it.uppercase() }
    }

    /**
     * Get file icon color for a language/extension.
     * Returns the hex color string for use in the file tree.
     */
    fun getFileIconColor(extension: String): Long {
        return extensionToColorMap[extension.lowercase()] ?: 0xFFA0A0A0
    }

    // Comprehensive extension → Monaco language mapping
    private val extensionToLanguageMap = mapOf(
        // Web fundamentals
        "html" to "html",
        "htm" to "html",
        "xhtml" to "html",
        "css" to "css",
        "scss" to "scss",
        "sass" to "scss",
        "less" to "less",
        "js" to "javascript",
        "jsx" to "javascript",
        "mjs" to "javascript",
        "cjs" to "javascript",
        "ts" to "typescript",
        "tsx" to "typescript",
        "mts" to "typescript",
        "cts" to "typescript",

        // JVM languages
        "java" to "java",
        "kt" to "kotlin",
        "kts" to "kotlin",
        "groovy" to "groovy",
        "gradle" to "groovy",
        "scala" to "scala",

        // Systems programming
        "c" to "c",
        "h" to "c",
        "cpp" to "cpp",
        "cc" to "cpp",
        "cxx" to "cpp",
        "hpp" to "cpp",
        "hxx" to "cpp",
        "cs" to "csharp",
        "rs" to "rust",
        "go" to "go",
        "swift" to "swift",
        "m" to "objective-c",
        "mm" to "objective-c",

        // Scripting languages
        "py" to "python",
        "pyw" to "python",
        "rb" to "ruby",
        "php" to "php",
        "pl" to "perl",
        "pm" to "perl",
        "lua" to "lua",
        "r" to "r",
        "R" to "r",
        "dart" to "dart",
        "ex" to "elixir",
        "exs" to "elixir",
        "erl" to "erlang",
        "hrl" to "erlang",
        "clj" to "clojure",
        "cljs" to "clojure",

        // Shell
        "sh" to "shell",
        "bash" to "shell",
        "zsh" to "shell",
        "fish" to "shell",
        "ps1" to "powershell",
        "psm1" to "powershell",
        "bat" to "bat",
        "cmd" to "bat",

        // Data formats
        "json" to "json",
        "jsonc" to "json",
        "json5" to "json",
        "xml" to "xml",
        "xsd" to "xml",
        "xsl" to "xml",
        "xslt" to "xml",
        "svg" to "xml",
        "yaml" to "yaml",
        "yml" to "yaml",
        "toml" to "toml",
        "ini" to "ini",
        "cfg" to "ini",
        "conf" to "ini",
        "properties" to "ini",
        "csv" to "plaintext",

        // Markup / Documentation
        "md" to "markdown",
        "markdown" to "markdown",
        "mdx" to "markdown",
        "tex" to "latex",
        "latex" to "latex",
        "rst" to "restructuredtext",
        "adoc" to "plaintext",
        "asciidoc" to "plaintext",

        // Database
        "sql" to "sql",
        "mysql" to "sql",
        "pgsql" to "sql",
        "sqlite" to "sql",
        "graphql" to "graphql",
        "gql" to "graphql",

        // DevOps / Config
        "dockerfile" to "dockerfile",
        "tf" to "hcl",
        "hcl" to "hcl",
        "proto" to "protobuf",

        // Misc
        "diff" to "diff",
        "patch" to "diff",
        "log" to "plaintext",
        "txt" to "plaintext",
        "text" to "plaintext",
        "env" to "plaintext",
        "gitignore" to "plaintext",
        "editorconfig" to "ini",

        // Functional programming
        "hs" to "haskell",
        "lhs" to "haskell",
        "fs" to "fsharp",
        "fsx" to "fsharp",
        "ml" to "ocaml",
        "mli" to "ocaml",

        // Other
        "vue" to "html",
        "svelte" to "html",
        "astro" to "html",
        "zig" to "zig",
        "nim" to "nim",
        "v" to "v",
        "wasm" to "wat",
        "wat" to "wat"
    )

    // Special file names that override extension-based detection
    private val specialFileNames = mapOf(
        "dockerfile" to "dockerfile",
        "makefile" to "makefile",
        "cmakelists.txt" to "cmake",
        "gemfile" to "ruby",
        "rakefile" to "ruby",
        "vagrantfile" to "ruby",
        "jenkinsfile" to "groovy",
        "build.gradle" to "groovy",
        "build.gradle.kts" to "kotlin",
        "settings.gradle" to "groovy",
        "settings.gradle.kts" to "kotlin",
        "pom.xml" to "xml",
        "package.json" to "json",
        "tsconfig.json" to "json",
        "compose.yaml" to "yaml",
        "docker-compose.yml" to "yaml",
        ".gitignore" to "plaintext",
        ".env" to "plaintext",
        ".env.local" to "plaintext",
        ".env.development" to "plaintext",
        ".env.production" to "plaintext",
        ".editorconfig" to "ini",
        ".prettierrc" to "json",
        ".eslintrc" to "json",
        ".babelrc" to "json"
    )

    // Language display names
    private val languageDisplayNames = mapOf(
        "javascript" to "JavaScript",
        "typescript" to "TypeScript",
        "html" to "HTML",
        "css" to "CSS",
        "scss" to "SCSS",
        "less" to "Less",
        "json" to "JSON",
        "xml" to "XML",
        "yaml" to "YAML",
        "markdown" to "Markdown",
        "python" to "Python",
        "java" to "Java",
        "kotlin" to "Kotlin",
        "csharp" to "C#",
        "cpp" to "C++",
        "c" to "C",
        "go" to "Go",
        "rust" to "Rust",
        "swift" to "Swift",
        "ruby" to "Ruby",
        "php" to "PHP",
        "sql" to "SQL",
        "shell" to "Shell",
        "powershell" to "PowerShell",
        "bat" to "Batch",
        "dockerfile" to "Dockerfile",
        "plaintext" to "Plain Text",
        "dart" to "Dart",
        "scala" to "Scala",
        "groovy" to "Groovy",
        "graphql" to "GraphQL",
        "lua" to "Lua",
        "perl" to "Perl",
        "r" to "R",
        "haskell" to "Haskell",
        "fsharp" to "F#",
        "elixir" to "Elixir",
        "erlang" to "Erlang",
        "clojure" to "Clojure",
        "objective-c" to "Objective-C",
        "latex" to "LaTeX",
        "toml" to "TOML",
        "ini" to "INI",
        "diff" to "Diff"
    )

    // Extension to icon color mapping
    private val extensionToColorMap = mapOf(
        "kt" to 0xFFA97BFF,  // Kotlin purple
        "kts" to 0xFFA97BFF,
        "java" to 0xFFE76F00,  // Java orange
        "js" to 0xFFE8D44D,   // JS yellow
        "jsx" to 0xFFE8D44D,
        "mjs" to 0xFFE8D44D,
        "ts" to 0xFF3178C6,   // TS blue
        "tsx" to 0xFF3178C6,
        "py" to 0xFF3572A5,   // Python blue
        "html" to 0xFFE34C26,  // HTML orange
        "htm" to 0xFFE34C26,
        "css" to 0xFF563D7C,  // CSS purple
        "scss" to 0xFFCD6799,  // SCSS pink
        "json" to 0xFFCBCB41,  // JSON yellow
        "xml" to 0xFFE37933,  // XML orange
        "md" to 0xFF519ABA,   // Markdown blue
        "rs" to 0xFFDEA584,   // Rust copper
        "go" to 0xFF00ADD8,   // Go cyan
        "rb" to 0xFFCC342D,   // Ruby red
        "php" to 0xFF777BB4,  // PHP purple
        "swift" to 0xFFF05138, // Swift orange
        "c" to 0xFF555555,    // C gray
        "cpp" to 0xFFF34B7D,  // C++ pink
        "cs" to 0xFF178600,   // C# green
        "dart" to 0xFF00B4AB,  // Dart teal
        "sql" to 0xFFE38C00,  // SQL orange
        "sh" to 0xFF89E051,   // Shell green
        "yaml" to 0xFFCB171E, // YAML red
        "yml" to 0xFFCB171E,
        "toml" to 0xFF9C4121,  // TOML brown
        "gradle" to 0xFF02303A // Gradle dark teal
    )
}
