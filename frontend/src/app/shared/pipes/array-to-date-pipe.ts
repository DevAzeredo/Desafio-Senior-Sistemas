import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'arrayToDate',
  standalone: true,
})
export class ArrayToDatePipe implements PipeTransform {
  transform(value: number[]): Date | null {
    if (!value || value.length < 5) {
      return null;
    }
    return new Date(value[0], value[1] - 1, value[2], value[3], value[4]);
  }
}