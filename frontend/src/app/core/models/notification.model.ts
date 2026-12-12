export type TypeNotification =
  | 'INTERNSHIP_CREATED'
  | 'TEACHER_ASSIGNED'
  | 'STUDENT_ASSIGNED'
  | 'PROGRESS_UPDATED'
  | 'DELIVERABLE_ADDED'
  | 'MEETING_CREATED'
  | 'MEETING_DELETED'
  | 'OBSERVATION_ADDED'
  | 'INTERNSHIP_VALIDATED';


export interface Notification {

  id: number;

  titre: string;

  message: string;

  type: TypeNotification;

  dateCreation: string;

  lue: boolean;

  lien: string | null;
}


export interface NotificationCount {

  count: number;
}
