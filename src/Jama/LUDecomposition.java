package Jama;

   /** LU Decomposition.
   <P>
   For an m-by-n matrix A with m >= n, the LU decomposition is an m-by-n
   unit lower triangular matrix L, an n-by-n upper triangular matrix U,
   and a permutation vector piv of length m so that A(piv,:) = L*U.
   If m < n, then L is m-by-m and U is m-by-n.
   <P>
   The LU decompostion with pivoting always exists, even if the matrix is
   singular, so the constructor will never fail.  The primary use of the
   LU decomposition is in the solution of square systems of simultaneous
   linear equations.  This will fail if isNonsingular() returns false.
   */

public class LUDecomposition implements java.io.Serializable {

/* ------------------------
   Class variables
 * ------------------------ */

   /** Array for internal storage of decomposition.
   @serial internal array storage.
   */
   private double[][] LU;

   /** Row and column dimensions, and pivot sign.
   @serial column dimension.
   @serial row dimension.
   @serial pivot sign.
   */
   private int m, n, pivsign; 

   /** Internal storage of pivot vector.
   @serial pivot vector.
   */
   private int[] piv;
   
   public static boolean copyFlag = true;

/* ------------------------
   Constructor
 * ------------------------ */

   /** LU Decomposition
       Structure to access L, U and piv.
   @param  A Rectangular matrix
   @param  linpackflag   Use Gaussian elimination.  Actual value ignored.
   */

   public LUDecomposition (Matrix A, int linpackflag) {

   // Use a "left-looking", dot-product, Crout/Doolittle algorithm.

      LU = A.getArrayCopy();
      m = A.getRowDimension();
      n = A.getColumnDimension();
      piv = new int[m];
      for (int i = 0; i < m; i++) {
         piv[i] = i;
      }
      pivsign = 1;
      double[] LUrowi;
      double[] LUcolj = new double[m];

      // Outer loop.

      for (int j = 0; j < n; j++) {

         // Make a copy of the j-th column to localize references.

         for (int i = 0; i < m; i++) {
            LUcolj[i] = LU[i][j];
         }

         // Apply previous transformations.

         for (int i = 0; i < m; i++) {
            LUrowi = LU[i];

            // Most of the time is spent in the following dot product.

            int kmax = Math.min(i,j);
            double s = 0.0;
            for (int k = 0; k < kmax; k++) {
               s += LUrowi[k]*LUcolj[k];
            }

            LUrowi[j] = LUcolj[i] -= s;
         }
   
         // Find pivot and exchange if necessary.

         int p = j;
         for (int i = j+1; i < m; i++) {
            if (Math.abs(LUcolj[i]) > Math.abs(LUcolj[p])) {
               p = i;
            }
         }
         if (p != j) {
            for (int k = 0; k < n; k++) {
               double t = LU[p][k]; LU[p][k] = LU[j][k]; LU[j][k] = t;
            }
            int k = piv[p]; piv[p] = piv[j]; piv[j] = k;
            pivsign = -pivsign;
         }

         // Compute multipliers.
         
         if (j < m & LU[j][j] != 0.0) {
            for (int i = j+1; i < m; i++) {
               LU[i][j] /= LU[j][j];
            }
         }
      }
   }

/* ------------------------
   Temporary, experimental code.
   ------------------------ */

   /** LU Decomposition, computed by Gaussian elimination.
   <P>
   This constructor computes L and U with the "daxpy"-based elimination
   algorithm used in LINPACK and MATLAB.  In Java, we suspect the dot-product,
   Crout algorithm will be faster.  We have temporarily included this
   constructor until timing experiments confirm this suspicion.
   <P>
   @param  A             Rectangular matrix
   @return               Structure to access L, U and piv.
   */

   public LUDecomposition(Matrix A) {
	    // Initialize (assumes A is square: m == n).
	    LU = copyFlag ? A.getArrayCopy() : A.getArray();
	    copyFlag = true;
	    n = A.getRowDimension();
	    m = n;
	    piv = new int[n];
	    for (int i = 0; i < n; i++) {
	        piv[i] = i;
	    }
	    pivsign = 1;

	    if (n <= 1) {
	        return;
	    }

	    // 1. Compute lower and upper bandwidths via cache-friendly row scans.
	    int lowerBandwidth = 0;
	    int upperBandwidth = 0;
	    for (int i = 0; i < n; i++) {
	        double[] rowI = LU[i];
	        int maxLeft = i - lowerBandwidth;
	        for (int j = 0; j < maxLeft; j++) {
	            if (rowI[j] != 0.0) {
	                lowerBandwidth = i - j;
	                break;
	            }
	        }
	        int minRight = i + upperBandwidth;
	        for (int j = n - 1; j > minRight; j--) {
	            if (rowI[j] != 0.0) {
	                upperBandwidth = j - i;
	                break;
	            }
	        }
	    }

	    int bandSpan = lowerBandwidth + upperBandwidth;
	    int[] nonZeroCols = new int[Math.min(n, bandSpan)];

	    // 2. Main elimination loop (last column n - 1 requires no elimination).
	    for (int k = 0; k < n - 1; k++) {
	        int maxRow = Math.min(n, k + 1 + lowerBandwidth);
	        int maxColumn = Math.min(n, k + 1 + bandSpan);

	        // Find pivot in column k.
	        int p = k;
	        double maxAbs = Math.abs(LU[k][k]);
	        for (int i = k + 1; i < maxRow; i++) {
	            double absVal = Math.abs(LU[i][k]);
	            if (absVal > maxAbs) {
	                maxAbs = absVal;
	                p = i;
	            }
	        }

	        // Exchange row references in O(1) time.
	        if (p != k) {
	            double[] tempRow = LU[p];
	            LU[p] = LU[k];
	            LU[k] = tempRow;

	            int tempPiv = piv[p];
	            piv[p] = piv[k];
	            piv[k] = tempPiv;
	            pivsign = -pivsign;
	        }

	        // Compute multipliers and eliminate k-th column.
	        double[] rowK = LU[k];
	        double pivotVal = rowK[k];
	        if (pivotVal != 0.0) {
	            int count = 0;
	            for (int j = k + 1; j < maxColumn; j++) {
	                if (rowK[j] != 0.0) {
	                    nonZeroCols[count++] = j;
	                }
	            }

	            for (int i = k + 1; i < maxRow; i++) {
	                double[] rowI = LU[i];
	                double lik = rowI[k];
	                if (lik != 0.0) {
	                    double mult = lik / pivotVal;
	                    rowI[k] = mult;
	                    for (int c = 0; c < count; c++) {
	                        int j = nonZeroCols[c];
	                        rowI[j] -= mult * rowK[j];
	                    }
	                }
	            }
	        }
	    }
	}

/* ------------------------
   End of temporary code.
 * ------------------------ */

/* ------------------------
   Public Methods
 * ------------------------ */

   /** Is the matrix nonsingular?
   @return     true if U, and hence A, is nonsingular.
   */

   public boolean isNonsingular () {
      for (int j = 0; j < n; j++) {
         if (LU[j][j] == 0)
            return false;
      }
      return true;
   }

   /** Return lower triangular factor
   @return     L
   */

   public Matrix getL () {
      Matrix X = new Matrix(m,n);
      double[][] L = X.getArray();
      for (int i = 0; i < m; i++) {
         for (int j = 0; j < n; j++) {
            if (i > j) {
               L[i][j] = LU[i][j];
            } else if (i == j) {
               L[i][j] = 1.0;
            } else {
               L[i][j] = 0.0;
            }
         }
      }
      return X;
   }

   /** Return upper triangular factor
   @return     U
   */

   public Matrix getU () {
      Matrix X = new Matrix(n,n);
      double[][] U = X.getArray();
      for (int i = 0; i < n; i++) {
         for (int j = 0; j < n; j++) {
            if (i <= j) {
               U[i][j] = LU[i][j];
            } else {
               U[i][j] = 0.0;
            }
         }
      }
      return X;
   }

   /** Return pivot permutation vector
   @return     piv
   */

   public int[] getPivot () {
      int[] p = new int[m];
      for (int i = 0; i < m; i++) {
         p[i] = piv[i];
      }
      return p;
   }

   /** Return pivot permutation vector as a one-dimensional double array
   @return     (double) piv
   */

   public double[] getDoublePivot () {
      double[] vals = new double[m];
      for (int i = 0; i < m; i++) {
         vals[i] = (double) piv[i];
      }
      return vals;
   }

   /** Determinant
   @return     det(A)
   @exception  IllegalArgumentException  Matrix must be square
   */

   public double det () {
      if (m != n) {
         throw new IllegalArgumentException("Matrix must be square.");
      }
      double d = (double) pivsign;
      for (int j = 0; j < n; j++) {
         d *= LU[j][j];
      }
      return d;
   }

   /** Solve A*X = B
   @param  B   A Matrix with as many rows as A and any number of columns.
   @return     X so that L*U*X = B(piv,:)
   @exception  IllegalArgumentException Matrix row dimensions must agree.
   @exception  RuntimeException  Matrix is singular.
   */

   public Matrix solve(Matrix B) {
	    if (B.getRowDimension() != n) {
	        throw new IllegalArgumentException("Matrix row dimensions must agree.");
	    }
	    if (!this.isNonsingular()) {
	        throw new RuntimeException("Matrix is singular.");
	    }

	    int nx = B.getColumnDimension();
	    Matrix Xmat = B.getMatrix(piv, 0, nx - 1);
	    double[][] X = Xmat.getArray();

	    if (nx == 1) {
	        // Forward substitution: Solve L * Y = B(piv, :)
	        for (int k = 0; k < n - 1; k++) {
	            double xk = X[k][0];
	            if (xk != 0.0) {
	                for (int i = k + 1; i < n; i++) {
	                    double lik = LU[i][k];
	                    if (lik != 0.0) {
	                        X[i][0] -= xk * lik;
	                    }
	                }
	            }
	        }

	        // Back substitution: Solve U * X = Y (row-major dot product)
	        for (int i = n - 1; i >= 0; i--) {
	            double[] rowU = LU[i];
	            double sum = X[i][0];
	            for (int j = i + 1; j < n; j++) {
	                double uij = rowU[j];
	                if (uij != 0.0) {
	                    sum -= uij * X[j][0];
	                }
	            }
	            double res = sum / rowU[i];
	            if (!Double.isFinite(res)) {
	                throw new RuntimeException("Solver failed.");
	            }
	            X[i][0] = res;
	        }
	    } else {
	        // Multi-RHS Forward substitution: Solve L * Y = B(piv, :)
	        for (int k = 0; k < n - 1; k++) {
	            double[] xk = X[k];
	            for (int i = k + 1; i < n; i++) {
	                double lik = LU[i][k];
	                if (lik != 0.0) {
	                    double[] xi = X[i];
	                    for (int j = 0; j < nx; j++) {
	                        xi[j] -= xk[j] * lik;
	                    }
	                }
	            }
	        }

	        // Multi-RHS Back substitution: Solve U * X = Y
	        for (int k = n - 1; k >= 0; k--) {
	            double[] xk = X[k];
	            double invUkk = 1.0 / LU[k][k];
	            for (int j = 0; j < nx; j++) {
	                double val = xk[j] * invUkk;
	                if (!Double.isFinite(val)) {
	                    throw new RuntimeException("Solver failed.");
	                }
	                xk[j] = val;
	            }

	            for (int i = 0; i < k; i++) {
	                double uik = LU[i][k];
	                if (uik != 0.0) {
	                    double[] xi = X[i];
	                    for (int j = 0; j < nx; j++) {
	                        xi[j] -= xk[j] * uik;
	                    }
	                }
	            }
	        }
	    }
	    return Xmat;
	}
  private static final long serialVersionUID = 1;
}
