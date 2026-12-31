# ============================================================================
# :core:network — consumer R8 rules
# ============================================================================

# Gson matches an answer by field name (poster_path, release_date ...). Renaming
# one of them makes Gson return an object with that field empty.
-keep class az.pekstudios.pekmovies.core.network.remote.** {
    <init>(...);
    <fields>;
    <methods>;
}

# The general rules for Retrofit and Gson are in :platform:network.
