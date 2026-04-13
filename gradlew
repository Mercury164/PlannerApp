#!/usr/bin/env sh

# Fallback script. Android Studio can regenerate the wrapper if needed.
exec gradle "$@"
