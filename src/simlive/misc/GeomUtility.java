package simlive.misc;

import Jama.Matrix;
import simlive.SimLive;

public abstract class GeomUtility {
	
	private final static double ZERO = 1E-25;

	public static Matrix getRotationMatrixX(double angle) {
		Matrix rot = new Matrix(3, 3);
		double cosAngle = Math.cos(angle);
		double sinAngle = Math.sin(angle);
		rot.set(0, 0, 1);
		rot.set(1, 1, cosAngle);
		rot.set(1, 2, -sinAngle);
		rot.set(2, 1, sinAngle);
		rot.set(2, 2, cosAngle);
		return rot;
	}
	
	public static Matrix getRotationMatrixY(double angle) {
		Matrix rot = new Matrix(3, 3);
		double cosAngle = Math.cos(angle);
		double sinAngle = Math.sin(angle);
		rot.set(0, 0, cosAngle);
		rot.set(0, 2, sinAngle);
		rot.set(1, 1, 1);
		rot.set(2, 0, -sinAngle);
		rot.set(2, 2, cosAngle);
		return rot;
	}
	
	public static Matrix getRotationMatrixZ(double angle) {
		Matrix rot = new Matrix(3, 3);
		double cosAngle = Math.cos(angle);
		double sinAngle = Math.sin(angle);
		rot.set(0, 0, cosAngle);
		rot.set(0, 1, -sinAngle);
		rot.set(1, 0, sinAngle);
		rot.set(1, 1, cosAngle);
		rot.set(2, 2, 1);
		return rot;
	}
	
	public static Matrix getRotationMatrix(double angle, double[] axis) {
		double length = Math.sqrt(axis[0]*axis[0]+axis[1]*axis[1]+axis[2]*axis[2]);
		if (length > SimLive.ZERO_TOL) {
			axis[0] /= length;
			axis[1] /= length;
			axis[2] /= length;
			Matrix rot = new Matrix(3, 3);
			double cosAngle = Math.cos(angle);
			double sinAngle = Math.sin(angle);
			rot.set(0, 0, axis[0]*axis[0]*(1-cosAngle)+cosAngle);
			rot.set(0, 1, axis[0]*axis[1]*(1-cosAngle)-axis[2]*sinAngle);
			rot.set(0, 2, axis[0]*axis[2]*(1-cosAngle)+axis[1]*sinAngle);
			rot.set(1, 0, axis[0]*axis[1]*(1-cosAngle)+axis[2]*sinAngle);
			rot.set(1, 1, axis[1]*axis[1]*(1-cosAngle)+cosAngle);
			rot.set(1, 2, axis[1]*axis[2]*(1-cosAngle)-axis[0]*sinAngle);
			rot.set(2, 0, axis[0]*axis[2]*(1-cosAngle)-axis[1]*sinAngle);
			rot.set(2, 1, axis[1]*axis[2]*(1-cosAngle)+axis[0]*sinAngle);
			rot.set(2, 2, axis[2]*axis[2]*(1-cosAngle)+cosAngle);
			return rot;
		}
		else {
			return Matrix.identity(3, 3);
		}
	}
	
	public static Matrix getRotationMatrixByThreePoints(double[] p0, double[] p1, double[] p2) {
		Matrix d0 = new Matrix(p1, 3).minus(new Matrix(p0, 3));
		Matrix d1 = new Matrix(p2, 3).minus(new Matrix(p0, 3));
		Matrix d2 = d0.crossProduct(d1);
		if (d2.normF() > SimLive.ZERO_TOL) {
			d1 = d2.crossProduct(d0);
			Matrix R = new Matrix(3, 3);
			R.setMatrix(0, 0, d0.times(1.0/d0.normF()));
			R.setMatrix(0, 1, d1.times(1.0/d1.normF()));
			R.setMatrix(0, 2, d2.times(1.0/d2.normF()));
			return R;
		}
		return null;
	}
	
	public static double[] intersect(double[] p0, double[] p1, double[] q0, double[] q1) {
		double[] intersectionPoint = new double[2];
		double[] params = getIntersectionParams(p0[0], p0[1], p1[0], p1[1], q0[0], q0[1], q1[0], q1[1]);
		if (Math.abs(params[0]) < ZERO) {
			intersectionPoint[0] = (p0[0]+q0[0])*0.5;
			intersectionPoint[1] = (p0[1]+q0[1])*0.5;
		}
		else {
			intersectionPoint[0] = p0[0]+(p1[0]-p0[0])*params[1];
			intersectionPoint[1] = p0[1]+(p1[1]-p0[1])*params[1];
		}
		return intersectionPoint;
	}

	public static boolean doLineSegmentsIntersect(double[] p0, double[] p1, double[] q0, double[] q1) {
		double[] params = getIntersectionParams(p0[0], p0[1], p1[0], p1[1], q0[0], q0[1], q1[0], q1[1]);
		if (Math.abs(params[0]) < ZERO || params[1] < 0.0 || params[1] > 1.0 ||
				params[2] < 0.0 || params[2] > 1.0) return false;
		return true;
	}
	
	private static double[] getIntersectionParams(double x1, double y1, double x2, double y2,
			double x3, double y3, double x4, double y4) {
		double[] params = new double[3];
		/* denominator */
		params[0] = (y4 - y3) * (x2 - x1) - (x4 - x3) * (y2 - y1);
		/* ua */
		params[1] = ((x4 - x3) * (y1 - y3) - (y4 - y3) * (x1 - x3)) / params[0];
		/* ub */
		params[2] = ((x2 - x1) * (y1 - y3) - (y2 - y1) * (x1 - x3)) / params[0];
		return params;
	}
	
	public static double distancePointToLineSegment(double[] point, double[] p0, double[] p1) {
		double[] point_p0 = new double[3];
		point_p0[0] = p0[0]-point[0];
		point_p0[1] = p0[1]-point[1];
		point_p0[2] = p0[2]-point[2];
		double[] point_p1 = new double[3];
		point_p1[0] = p1[0]-point[0];
		point_p1[1] = p1[1]-point[1];
		point_p1[2] = p1[2]-point[2];
		double dist = Math.min(Math.sqrt(point_p0[0]*point_p0[0]+point_p0[1]*point_p0[1]+point_p0[2]*point_p0[2]),
							   Math.sqrt(point_p1[0]*point_p1[0]+point_p1[1]*point_p1[1]+point_p1[2]*point_p1[2]));
		double[] lineVec = new double[3];
		lineVec[0] = p1[0]-p0[0];
		lineVec[1] = p1[1]-p0[1];
		lineVec[2] = p1[2]-p0[2];
		if (point_p0[0]*lineVec[0]+point_p0[1]*lineVec[1]+point_p0[2]*lineVec[2] < 0.0 &&
			point_p1[0]*lineVec[0]+point_p1[1]*lineVec[1]+point_p1[2]*lineVec[2] > 0.0) {
			dist = normalDistancePointToLineSegment(point, p0, p1);
		}
		return dist;
	}
	
	public static double normalDistancePointToLineSegment(double[] point, double[] p0, double[] p1) {
		double[] lineVec = new double[3];
		lineVec[0] = p1[0]-p0[0];
		lineVec[1] = p1[1]-p0[1];
		lineVec[2] = p1[2]-p0[2];
		double length = Math.sqrt(lineVec[0]*lineVec[0]+lineVec[1]*lineVec[1]+lineVec[2]*lineVec[2]);
		lineVec[0] /= length;
		lineVec[1] /= length;
		lineVec[2] /= length;
		double scal = (point[0]-p0[0])*lineVec[0]+(point[1]-p0[1])*lineVec[1]+(point[2]-p0[2])*lineVec[2];
		double[] diff = new double[3];
		diff[0] = point[0]-p0[0]-scal*lineVec[0];
		diff[1] = point[1]-p0[1]-scal*lineVec[1];
		diff[2] = point[2]-p0[2]-scal*lineVec[2];
		return Math.sqrt(diff[0]*diff[0]+diff[1]*diff[1]+diff[2]*diff[2]);
	}
	
	public static double anglePointToLineSegmentNormal(double[] point, double[] p0, double[] p1) {
		double[] point_p0 = new double[3];
		point_p0[0] = p0[0]-point[0];
		point_p0[1] = p0[1]-point[1];
		point_p0[2] = p0[2]-point[2];
		double[] point_p1 = new double[3];
		point_p1[0] = p1[0]-point[0];
		point_p1[1] = p1[1]-point[1];
		point_p1[2] = p1[2]-point[2];
		double[] lineVec = new double[3];
		lineVec[0] = p1[0]-p0[0];
		lineVec[1] = p1[1]-p0[1];
		lineVec[2] = p1[2]-p0[2];
		double length = Math.sqrt(lineVec[0]*lineVec[0]+lineVec[1]*lineVec[1]+lineVec[2]*lineVec[2]);
		lineVec[0] /= length;
		lineVec[1] /= length;
		lineVec[2] /= length;
		if (point_p0[0]*lineVec[0]+point_p0[1]*lineVec[1]+point_p0[2]*lineVec[2] > 0.0) {
			length = Math.sqrt(point_p0[0]*point_p0[0]+point_p0[1]*point_p0[1]+point_p0[2]*point_p0[2]);
			return Math.acos((lineVec[0]*point_p0[0]+lineVec[1]*point_p0[1]+lineVec[2]*point_p0[2])/(-length))-Math.PI/2.0;
		}
		else if (point_p1[0]*lineVec[0]+point_p1[1]*lineVec[1]+point_p1[2]*lineVec[2] < 0.0) {
			length = Math.sqrt(point_p1[0]*point_p1[0]+point_p1[1]*point_p1[1]+point_p1[2]*point_p1[2]);
			return Math.acos((lineVec[0]*point_p1[0]+lineVec[1]*point_p1[1]+lineVec[2]*point_p1[2])/length)-Math.PI/2.0;
		}
		else {
			return 0.0;
		}
	}
	
	public static boolean arePointsCoplanar(double[][] points, double tolerance) {
	    // Fewer than 4 points always lie on a common plane
	    if (points == null || points.length < 4) {
	        return true;
	    }

	    // 1. Define the first reference point P0
	    double x0 = points[0][0];
	    double y0 = points[0][1];
	    double z0 = points[0][2];

	    // 2. Find two additional points P1 and P2 that form a valid triangle (non-collinear)
	    double nx = 0, ny = 0, nz = 0;
	    boolean planeFound = false;

	    for (int i = 1; i < points.length - 1 && !planeFound; i++) {
	        double v1x = points[i][0] - x0;
	        double v1y = points[i][1] - y0;
	        double v1z = points[i][2] - z0;

	        // Vector v1 must have a non-zero length
	        double len1Sq = v1x * v1x + v1y * v1y + v1z * v1z;
	        if (len1Sq < 1e-16) continue;

	        for (int j = i + 1; j < points.length; j++) {
	            double v2x = points[j][0] - x0;
	            double v2y = points[j][1] - y0;
	            double v2z = points[j][2] - z0;

	            // Compute cross product v1 x v2
	            double cx = v1y * v2z - v1z * v2y;
	            double cy = v1z * v2x - v1x * v2z;
	            double cz = v1x * v2y - v1y * v2x;
	            double norm = Math.sqrt(cx * cx + cy * cy + cz * cz);

	            // Check that v1 and v2 are not parallel (sine of angle > 1e-6)
	            double len2Sq = v2x * v2x + v2y * v2y + v2z * v2z;
	            if (len2Sq > 1e-16 && norm > 1e-6 * Math.sqrt(len1Sq * len2Sq)) {
	                nx = cx / norm;
	                ny = cy / norm;
	                nz = cz / norm;
	                planeFound = true;
	                break;
	            }
	        }
	    }

	    // If all points lie on a single straight line, they are also coplanar
	    if (!planeFound) {
	        return true;
	    }

	    // 3. Check perpendicular distance of all points to the plane
	    for (int i = 0; i < points.length; i++) {
	        double dx = points[i][0] - x0;
	        double dy = points[i][1] - y0;
	        double dz = points[i][2] - z0;

	        double distance = Math.abs(dx * nx + dy * ny + dz * nz);
	        if (distance > tolerance) {
	            return false; // Point deviates too far from the plane
	        }
	    }

	    return true;
	}
	
	public static double getAreaOfPolygon(double[][] points) {
		double area = points[points.length-1][0]*points[0][1]-
				      points[points.length-1][1]*points[0][0];			
		for (int i = 0; i < points.length-1; i++) {
			area += points[i][0]*points[i+1][1]-
					points[i][1]*points[i+1][0];
		}
		return Math.abs(area)/2.0;
	}
	
	public static boolean isPointInTriangle(double[] p1, double[] p2, double[] p3, double[] pointIn, double[] pointOut)
	{
		double tol = SimLive.ZERO_TOL;
		double denominator = ((p2[1]-p3[1])*(p1[0]-p3[0])+(p3[0]-p2[0])*(p1[1]-p3[1]));
	 	double a = ((p2[1]-p3[1])*(pointIn[0]-p3[0])+(p3[0]-p2[0])*(pointIn[1]-p3[1]))/denominator;
	 	double b = ((p3[1]-p1[1])*(pointIn[0]-p3[0])+(p1[0]-p3[0])*(pointIn[1]-p3[1]))/denominator;
	 	double c = 1.0-a-b;
	 	
	 	if (pointOut != null) {
	 		pointOut[0] = pointIn[0];
	 		pointOut[1] = pointIn[1];
	 		pointOut[2] = a*p1[2]+b*p2[2]+c*p3[2];
	 	}
	 
	 	if (-tol <= a && a <= 1.0+tol && -tol <= b && b <= 1.0+tol && -tol <= c && c <= 1.0+tol) {
	 		return true;
	 	}
	 	return false;
	}
	
	public static boolean isPointInTriangle3d(double[] p1, double[] p2, double[] p3, double[] pointIn)
	{
		Matrix[] p = new Matrix[3];
		p[0] = new Matrix(p1, 3);
		p[1] = new Matrix(p2, 3);
		p[2] = new Matrix(p3, 3);
		Matrix q = new Matrix(pointIn, 3);
		Matrix nOld = null;
		for (int i = 0; i < 3; i++) {
			Matrix n = (p[(i+1)%3].minus(p[i])).crossProduct(q.minus(p[i]));
			if ((nOld != null && nOld.dotProduct(n) <= 0) || !Double.isFinite(n.get(0, 0))) {
				return false;
			}
			nOld = n;
		}
		return true;
	}
	
	public static boolean isPointInConvexPolygon(float[][] p, float[] pointIn)
	{
		if (p == null || pointIn == null) return false;
		for (int i = 0; i < p.length; i++) {
			float[] p0 = p[i];
			float[] p1 = p[(i+1)%p.length];
			float cp = (p1[0]-p0[0])*(pointIn[1]-p0[1])-(p1[1]-p0[1])*(pointIn[0]-p0[0]);
			if (cp < 0.0) return false;
		}
		return true;
	}
	
	public static double[] getIntersectionLinePlane(double[] linePoint, double[] lineDir,
			double[] A, double[] normal)
	{
		Matrix a = new Matrix(A, 3);
		Matrix lp = new Matrix(linePoint, 3);
		Matrix ld = new Matrix(lineDir, 3);
		Matrix n = new Matrix(normal, 3);
		double det = -ld.dotProduct(n);
		if (Math.abs(det) > SimLive.ZERO_TOL) {
			Matrix ao = lp.minus(a);
			double t = ao.dotProduct(n)/det;
			return lp.plus(ld.times(t)).getColumnPackedCopy();
		}
		else {
			return linePoint;
		}
	}
	
	public static double[] getIntersectionLinePlane(double[] linePoint, double[] lineDir,
			double[] A, double[] B, double[] C)
	{
		Matrix a = new Matrix(A, 3);
		Matrix b = new Matrix(B, 3);
		Matrix c = new Matrix(C, 3);
		Matrix e1 = b.minus(a);
		Matrix e2 = c.minus(a);
		Matrix n = e1.crossProduct(e2);
		return getIntersectionLinePlane(linePoint, lineDir, A, n.getColumnPackedCopy());
	}
	
	public static double[] getIntersectionLineCylinder(double[] linePoint, double[] lineDir,
			double[] cylinderPoint, double[] cylinderDir, double cylinderRadius, double cylinderLength)
	{	
		Matrix R = getRotationMatrix(Math.acos(cylinderDir[2]), new double[]{cylinderDir[1], -cylinderDir[0], 0});
		Matrix lDir = new Matrix(lineDir, 3);
		double[] dir = R.times(lDir).getColumnPackedCopy();
		double denominator = dir[0]*dir[0]+dir[1]*dir[1];
		if (Math.abs(denominator) < SimLive.ZERO_TOL) return null;
		Matrix lPoint = new Matrix(linePoint, 3);
		double[] lp = R.times(lPoint.minus(new Matrix(cylinderPoint, 3))).getColumnPackedCopy();
		double p_half = (lp[0]*dir[0]+lp[1]*dir[1])/denominator;
		double q = (lp[0]*lp[0]+lp[1]*lp[1]-cylinderRadius*cylinderRadius)/denominator;
		if (p_half*p_half-q < 0) return null;
		double sqrt = Math.sqrt(p_half*p_half-q);
		double t1 = -p_half+sqrt;
		if (lp[2]+dir[2]*t1 < 0 || lp[2]+dir[2]*t1 > cylinderLength) return null;
		return lPoint.plus(lDir.times(t1)).getColumnPackedCopy();
	}
	
	public static double[] getIntersectionLineSphere(double[] center, double radius, double[] linePoint, double[] lineDir) {
        Matrix L = new Matrix(new double[]{linePoint[0]-center[0], linePoint[1]-center[1], linePoint[2]-center[2]}, 3);
        Matrix lDir = new Matrix(lineDir, 3);
        double b = 2*lDir.dotProduct(L);
        double c = L.dotProduct(L)-(radius*radius);
        double discriminant = b*b-4*c;
        if (discriminant < 0) {
            return null;
        }
        double t1 = (-b+Math.sqrt(discriminant))/2;
        return new Matrix(linePoint, 3).plus(lDir.times(t1)).getColumnPackedCopy();
    }
}
