export interface LoginResponse {
  token: string;
  employeeNumber: string;
  fullName: string;
}

export interface Customer {
  id?: number;
  fullName: string;
  address: string;
  birthDate: string;
  phone: string;
  age?: number;
}

export interface Category {
  id: number;
  name: string;
  description: string;
  dailyRate: number;
}

export type VehicleStatus = 'DISPONIBLE' | 'RENTADO' | 'MANTENIMIENTO';

export interface Vehicle {
  id?: number;
  plate: string;
  brand: string;
  model: string;
  year: number | null;
  color: string;
  seats: number | null;
  transmission: string;
  dailyRate: number | null;
  status?: VehicleStatus;
  conditionNotes: string;
  categoryId: number | null;
  categoryName?: string;
}

export interface Rental {
  id: number;
  customerId: number;
  customerName: string;
  vehicleId: number;
  vehicleDescription: string;
  plate: string;
  employeeName: string;
  startDate: string;
  endDate: string;
  returnDate: string | null;
  dailyRate: number;
  estimatedTotal: number;
  finalTotal: number | null;
  status: 'ACTIVA' | 'FINALIZADA';
  startNotes: string;
  returnNotes: string;
}

export interface RentalReport {
  from: string | null;
  to: string | null;
  count: number;
  totalAmount: number;
  rentals: Rental[];
}

export interface AvailabilityReport {
  total: number;
  available: number;
  rented: number;
  maintenance: number;
  availableVehicles: Vehicle[];
}
