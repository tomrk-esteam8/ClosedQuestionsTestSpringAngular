export interface TestSummary {
  id: number;
  name: string;
  passCode: string;
  email: string;
}

export interface QuestionOptionView {
  optionNumber: number;
  text: string;
}

export interface AdminQuestionOptionView {
  optionNumber: number;
  text: string;
  correct: boolean;
}

export interface QuestionSummary {
  id: number;
  text: string;
  correctCount: number;
  imageUrl?: string;
  options: QuestionOptionView[];
}

export interface AdminQuestionSummary {
  id: number;
  text: string;
  correctCount: number;
  imageUrl?: string;
  options: AdminQuestionOptionView[];
}

export interface StudentLoginResponse {
  token: string;
  testName: string;
  questions: QuestionSummary[];
}

export interface SubmitAnswer {
  questionId: number;
  selectedOptions: number[];
}

export interface PerQuestionResult {
  questionId: number;
  scored: number;
  maxScore: number;
  warning?: string;
}

export interface SubmitTestResponse {
  score: number;
  maxScore: number;
  percent: number;
  perQuestion: PerQuestionResult[];
}

export interface ResultSummary {
  id: number;
  studentName: string;
  className: string;
  score: number;
  maxScore: number;
  percent: number;
  finishedAt: string;
}

export interface ResultDetails {
  id: number;
  testName: string;
  studentName: string;
  className: string;
  email: string;
  externalIp: string;
  internalIp: string;
  startedAt: string;
  finishedAt: string;
  score: number;
  maxScore: number;
  percent: number;
  perQuestion: PerQuestionResult[];
}
