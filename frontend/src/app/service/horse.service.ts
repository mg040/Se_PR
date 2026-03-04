
import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable, of } from 'rxjs';
import { environment } from 'src/environments/environment';
import { Horse, HorseCreate } from '../dto/horse';
import { HorseDetail, HorseParent, HorseUpdate } from '../dto/horse.dto';
import { formatIsoDate } from "../utils/date-helper";

const baseUri = environment.backendUrl + '/horses';

// Konstante für ungültiges Datum
const INVALID_DATE = new Date(NaN);

@Injectable({
  providedIn: 'root'
})
export class HorseService {

  constructor(
    private http: HttpClient
  ) { }

  /**
   * Delete a horse by its ID.
   */
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${baseUri}/${id}`);
  }

  /**
   * Get all horses stored in the system
   */
  getAll(): Observable<Horse[]> {
    return this.http.get<Horse[]>(baseUri)
      .pipe(
        map(horses => horses.map(horse => this.fixHorseDate(horse)))
      );
  }

  /**
   * Create a new horse in the system.
   */
  create(horse: HorseCreate): Observable<Horse> {
    console.log("Creating horse (payload pre-format):", horse);
    const payload = { ...horse };
    // convert Date to ISO String for backend
    (payload as any).dateOfBirth = horse.dateOfBirth ? formatIsoDate(horse.dateOfBirth) : null;
    console.log("Sending create payload:", payload);

    return this.http.post<Horse>(
      baseUri,
      payload
    ).pipe(
      map(createdHorse => this.fixHorseDate(createdHorse)) //correct date
    );
  }

  /**
   * Get the details of a single horse by its ID.
   */
  getById(id: number): Observable<HorseDetail> {
    return this.http.get<HorseDetail>(`${baseUri}/${id}`)
      .pipe(
        map(detailedHorse => this.fixHorseDetailDate(detailedHorse)) // Korrigiere Daten in der Antwort
      );
  }

  /**
   * Update an existing horse.
   */
  update(horse: HorseUpdate): Observable<HorseDetail> {
    console.log("Updating horse (payload pre-format):", horse);
    const payload = {
      ...horse,
      // convert Date to ISO String for backend
      dateOfBirth: horse.dateOfBirth ? formatIsoDate(horse.dateOfBirth) : null,
    };
    console.log("Sending update payload:", payload);

    return this.http.put<HorseDetail>(
      `${baseUri}/${horse.id}`,
      payload
    ).pipe(
      map(updatedHorse => this.fixHorseDetailDate(updatedHorse)) // Korrigiere Daten in der Antwort
    );
  }

  /**
   * Searches for horses by name (for parent autocomplete).
   */
  searchHorsesByName(name: string, limitTo: number): Observable<HorseParent[]> {
    const params = new HttpParams()
      .set('name', name)
      .set('limit', limitTo.toString());
    console.log(`Searching horses with name containing "${name}", limit ${limitTo}`);

    //backend returns HorseParent[]
    return this.http.get<HorseParent[]>(baseUri, { params })
      .pipe(
        map(parents => parents.map(p => this.fixHorseParentDate(p))) // Korrigiere Daten
      );
  }


  //  Helper

  // uses parseAndValidateDate on horse
  private fixHorseDate(horse: Horse): Horse {
    // Weist das Ergebnis (Date oder INVALID_DATE) zu
    horse.dateOfBirth = this.parseAndValidateDate(horse.dateOfBirth, `list horse ${horse.id ?? 'new'}`);
    return horse;
  }

  // uses parseAndValidateDate on HorseDetail and all parents
  private fixHorseDetailDate(horse: HorseDetail): HorseDetail {
    horse.dateOfBirth = this.parseAndValidateDate(horse.dateOfBirth, `detail horse ${horse.id}`);
    if (horse.mother) {
      horse.mother.dateOfBirth = this.parseAndValidateDate(horse.mother.dateOfBirth, `mother of horse ${horse.id}`);
    }
    if (horse.father) {
      horse.father.dateOfBirth = this.parseAndValidateDate(horse.father.dateOfBirth, `father of horse ${horse.id}`);
    }
    return horse;
  }

  // uses parseAndValidateDate auf HorseParent an
  private fixHorseParentDate(parent: HorseParent): HorseParent {
    parent.dateOfBirth = this.parseAndValidateDate(parent.dateOfBirth, `parent ${parent.id}`);
    return parent;
  }

  // returns a date  (or an invalid one anyway)
  private parseAndValidateDate(dateInput: any, context: string): Date { //
    if (dateInput instanceof Date && !isNaN(dateInput.getTime())) {
      return dateInput;
    }
    if (dateInput) {
      try {
        // try to parse it
        const parsedDate = new Date(dateInput as string | number);
        if (!isNaN(parsedDate.getTime())) {
          //valid
          return parsedDate;
        } else {
          // Parsing failed or invalid dates
          console.warn(`Received invalid date format for ${context}:`, dateInput);
          return INVALID_DATE;
        }
      } catch (e) {
        //any mistakes while parsing
        console.error(`Error parsing date for ${context}:`, dateInput, e);
        return INVALID_DATE;
      }
    }
    // no date provided or invalid one
    console.warn(`No date value provided for ${context}:`, dateInput);
    // we have to return a date even if it is invalid so....
    return INVALID_DATE;
  }

}
