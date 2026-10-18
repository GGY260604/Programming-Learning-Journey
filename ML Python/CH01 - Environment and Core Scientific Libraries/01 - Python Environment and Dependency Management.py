"""
FILE: 01 - Python Environment and Dependency Management.py
CHAPTER: CH01 - Environment and Core Scientific Libraries
TOPIC: Python Environment, Virtual Environments, Package Management, and Hardware Inspection

This executable note covers:
1. Python runtime inspection (interpreter, version, architecture).
2. Virtual environment verification and site-packages path resolution.
3. Automated dependency verification and minimum-version assertion for ML libraries.
4. Linear algebra backend diagnostics (BLAS / LAPACK bindings inside NumPy).
5. Threading configuration for numerical computation (OpenMP / MKL).
6. Hardware acceleration detection (NVIDIA CUDA / Apple MPS via PyTorch if installed).
"""

import os
import platform
import struct
import sys
from importlib import metadata


def print_section(title: str) -> None:
    """Helper utility to format terminal output sections cleanly."""
    print(f"\n{'=' * 75}\n{title}\n{'=' * 75}")


# ==============================================================================
# 1. RUNTIME & SYSTEM ARCHITECTURE
# ==============================================================================
print_section("1. RUNTIME & SYSTEM ARCHITECTURE")

print(f"Python Executable : {sys.executable}")
print(f"Python Version    : {sys.version.split()[0]} ({platform.python_implementation()})")
print(f"Operating System  : {platform.system()} {platform.release()} ({platform.machine()})")
print(f"Pointer Size      : {struct.calcsize('P') * 8}-bit architecture")

# Minimum Python requirement check (Machine Learning libraries generally require >= 3.9)
MIN_PYTHON = (3, 9)
current_python = sys.version_info[:2]
if current_python < MIN_PYTHON:
    print(f"[WARNING] Current Python {current_python} is older than recommended {MIN_PYTHON}.")
else:
    print(f"[OK] Python version satisfies minimum requirement (>={MIN_PYTHON[0]}.{MIN_PYTHON[1]}).")


# ==============================================================================
# 2. VIRTUAL ENVIRONMENT & ISOLATION CHECK
# ==============================================================================
print_section("2. VIRTUAL ENVIRONMENT & ISOLATION CHECK")

# In a standard virtual environment (venv/virtualenv), sys.prefix points to the
# isolated directory, while sys.base_prefix points to the global system Python.
is_venv = sys.prefix != getattr(sys, "base_prefix", sys.prefix)
env_path = os.environ.get("VIRTUAL_ENV", sys.prefix if is_venv else "None (Global System)")

print(f"Active Virtualenv : {is_venv}")
print(f"Environment Path  : {env_path}")
print(f"Base Prefix Path  : {getattr(sys, 'base_prefix', sys.prefix)}")

if not is_venv:
    print("[ALERT] You are running inside the GLOBAL Python environment.")
    print("        Best Practice: Always create an isolated virtual environment:")
    print("        > python -m venv .venv")
    print("        > source .venv/bin/activate  # macOS / Linux")
    print("        > .venv\\Scripts\\activate     # Windows")
else:
    print("[OK] Script is running within an isolated virtual environment.")


# ==============================================================================
# 3. CORE ML STACK DEPENDENCY AUDIT
# ==============================================================================
print_section("3. CORE ML STACK DEPENDENCY AUDIT")

# Target minimum versions recommended for modern ML pipelines
TARGET_DEPENDENCIES = {
    "numpy": "1.23.0",
    "scipy": "1.9.0",
    "pandas": "1.5.0",
    "matplotlib": "3.6.0",
    "seaborn": "0.12.0",
    "scikit-learn": "1.2.0",
    "joblib": "1.2.0",
}


def parse_version_tuple(ver_str: str) -> tuple:
    """Extract integer components for version comparison without external dependencies."""
    clean_ver = ver_str.split("+")[0].split("rc")[0].split("a")[0].split("b")[0]
    return tuple(int(part) for part in clean_ver.split(".") if part.isdigit())


installed_summary = {}

for package_name, min_version in TARGET_DEPENDENCIES.items():
    try:
        dist_version = metadata.version(package_name)
        current_tuple = parse_version_tuple(dist_version)
        required_tuple = parse_version_tuple(min_version)

        status = "[OK]" if current_tuple >= required_tuple else "[UPGRADE NEEDED]"
        print(f"{status:<18} {package_name:<14} : {dist_version:<10} (Required >= {min_version})")
        installed_summary[package_name] = dist_version
    except metadata.PackageNotFoundError:
        print(f"{'[MISSING]':<18} {package_name:<14} : Not installed. Run: pip install {package_name}")
        installed_summary[package_name] = None


# ==============================================================================
# 4. NUMERICAL ACCELERATION & LINEAR ALGEBRA BACKEND
# ==============================================================================
print_section("4. NUMERICAL ACCELERATION & LINEAR ALGEBRA BACKEND")

# NumPy delegates heavy array operations to optimized C/Fortran libraries
# like OpenBLAS, Intel MKL, or Apple Accelerate.
try:
    import numpy as np

    print(f"NumPy Location: {np.__file__}")

    # Inspect linked BLAS/LAPACK libraries
    print("\n--- BLAS / LAPACK Configuration ---")
    blas_info = np.__config__.show() if hasattr(np.__config__, "show") else "Config details unavailable"

    # Multithreading concurrency flags (controls CPU core utilization during matrix ops)
    print("--- Environment Multithreading Variables ---")
    thread_vars = [
        "OMP_NUM_THREADS",
        "MKL_NUM_THREADS",
        "OPENBLAS_NUM_THREADS",
        "VECLIB_MAXIMUM_THREADS",
        "NUMEXPR_NUM_THREADS",
    ]
    for var in thread_vars:
        print(f"{var:<24}: {os.environ.get(var, 'Not explicitly set (defaults to all cores)')}")

except ImportError:
    print("[SKIPPED] NumPy is not installed. Install via: pip install numpy")


# ==============================================================================
# 5. HARDWARE ACCELERATION DETECTION (OPTIONAL / DEEP LEARNING)
# ==============================================================================
print_section("5. HARDWARE ACCELERATION DETECTION (CUDA / MPS)")

try:
    import torch

    print(f"PyTorch Version : {torch.__version__}")
    cuda_available = torch.cuda.is_available()
    mps_available = hasattr(torch.backends, "mps") and torch.backends.mps.is_available()

    if cuda_available:
        device_count = torch.cuda.device_count()
        device_name = torch.cuda.get_device_name(0)
        print(f"CUDA Acceleration: Available ({device_count} GPU(s) detected: {device_name})")
    elif mps_available:
        print("Apple Metal Performance Shaders (MPS): Available (Apple Silicon acceleration)")
    else:
        print("Hardware Engine  : CPU only (No CUDA GPU or Apple Silicon MPS active)")
except ImportError:
    print("[INFO] PyTorch not installed. Skipping deep learning hardware checks.")
    print("       (Standard classical ML using Scikit-Learn runs directly on CPU/BLAS).")


# ==============================================================================
# 6. EXPORTING REPRODUCIBLE ENVIRONMENT MANIFESTS
# ==============================================================================
print_section("6. REPRODUCIBILITY & LOCKING BEST PRACTICES")

print(
    """
Key commands for dependency management in Python ML projects:

1. Standard PIP requirements file:
   pip freeze > requirements.txt
   pip install -r requirements.txt

2. Modern Fast Package Resolvers (uv / poetry / conda):
   - Using 'uv' (10-100x faster than pip):
     uv venv .venv
     uv pip install numpy pandas scikit-learn matplotlib seaborn
     uv pip compile pyproject.toml -o requirements.lock

   - Using 'conda' / 'mamba' (for compiled CUDA / non-python dependencies):
     conda env create -f environment.yml
     conda activate ml-env
"""
)

print(f"{'=' * 75}\nEXECUTION COMPLETE: Environment verification script finished.\n{'=' * 75}")

"""
================================================================================
THEORETICAL AND PRACTICAL SUMMARY
================================================================================
1. Why Python Virtual Environments Matter in ML:
   - ML libraries rely heavily on compiled C, C++, and Fortran binaries under the hood.
   - Upgrading a global package for one project can break the C-ABI or shared object
     dependencies (`.so` / `.dll`) of another project.
   - Always maintain one virtual environment per project.

2. BLAS / LAPACK & NumPy Performance:
   - High-level Python operations (`@`, `np.dot()`, matrix inversions, SVD) do not
     run in Python bytecode. They are dispatched to optimized BLAS (Basic Linear
     Algebra Subprograms) and LAPACK libraries.
   - Intel MKL (Math Kernel Library) provides peak throughput on Intel CPUs.
   - OpenBLAS is the standard open-source multi-threaded backend used across Linux/macOS/Windows.
   - If CPU utilization spikes to 100% on all cores during matrix math, it is controlled
     by the `OMP_NUM_THREADS` and `OPENBLAS_NUM_THREADS` variables.

3. Scikit-Learn & Joblib Parallelism:
   - Scikit-Learn uses `joblib` for parallel computing across multi-core processors
     (e.g., in Random Forests, Grid Searches, and cross-validation via `n_jobs=-1`).
   - Threading overhead vs Process overhead: Joblib uses process-based parallelism
     by default to bypass Python's Global Interpreter Lock (GIL).
================================================================================
"""